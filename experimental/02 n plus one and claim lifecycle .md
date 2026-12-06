# Experiment 2: The N+1 problem and the claim lifecycle

**Step:** 3c · **Concepts:** lazy loading, the N+1 problem, fetch joins, transactions, cascade, dirty checking, the claim state machine

## What it shows

- Loading a list of claims, then touching each claim's lazy `policy`, runs 1 + N queries.
- A fetch join (`findAllWithPolicy`) loads the same data in 1 query.
- Saving a claim also saves its history entries, through `cascade = CascadeType.ALL`.
- Inside a transaction, changes to a loaded entity are saved without calling `save()` (dirty checking).
- Every status change records a history row automatically.

## Before you run it

1. `ClaimRepository` must contain the fetch-join method:

   ```java
   @Query("select c from Claim c join fetch c.policy")
   List<Claim> findAllWithPolicy();
   ```

2. The tables must be empty, or registering Asha fails with "Email already registered". In pgAdmin:

   ```sql
   DELETE FROM claims;
   DELETE FROM policies;
   DELETE FROM customers;
   ```

## How to run it

1. Paste the method below into `ClaimpilotApplication`, under `main`.
2. Add the imports: `Claim`, `ClaimRepository`, `Customer`, `CustomerService`, `Policy`, `PolicyRepository`, `PolicyType`, `CommandLineRunner`, `Bean`, `TransactionTemplate` (from `org.springframework.transaction.support`), `BigDecimal`, `LocalDate`, `ArrayList`, `List`, `UUID`.
3. Run the app and search the console for `>>>`.
4. Delete the method afterwards and press Ctrl+Alt+O. Keep `findAllWithPolicy()`.

## The code

```java
@Bean
CommandLineRunner nPlusOneDemo(CustomerService customerService,
                               PolicyRepository policies,
                               ClaimRepository claims,
                               TransactionTemplate tx) {
    return args -> {
        // ---------- SETUP: 1 customer, 3 policies, 1 claim on each ----------
        Customer asha = customerService.register(new Customer(
                "Asha", "Rao", "asha@example.com", "425-555-0100", LocalDate.of(1990, 5, 1)));

        List<Claim> saved = new ArrayList<>();
        for (int i = 1; i <= 3; i++) {
            Policy policy = policies.save(new Policy(asha, "POL-00000" + i, PolicyType.AUTO,
                    new BigDecimal("10000.00"), new BigDecimal("500.00"),
                    LocalDate.of(2026, 1, 1), LocalDate.of(2027, 1, 1)));
            saved.add(claims.save(new Claim(policy, "CLM-2026-00000" + i,
                    LocalDate.of(2026, 11, 20), "Test claim " + i, new BigDecimal("2500.00"))));
        }
        UUID firstClaimId = saved.get(0).getId();
        System.out.println(">>> SETUP DONE: 3 policies, 3 claims");

        // ---------- 1. THE PROBLEM: findAll(), then touch each claim's policy ----------
        System.out.println(">>> N+1 PROBLEM: findAll()");
        tx.executeWithoutResult(status -> {
            for (Claim c : claims.findAll()) {
                System.out.println(">>>   " + c.getClaimNumber() + " -> " + c.getPolicy().getPolicyNumber());
            }
        });

        // ---------- 2. THE FIX: load claims and policies together ----------
        System.out.println(">>> FIXED: findAllWithPolicy()");
        tx.executeWithoutResult(status -> {
            for (Claim c : claims.findAllWithPolicy()) {
                System.out.println(">>>   " + c.getClaimNumber() + " -> " + c.getPolicy().getPolicyNumber());
            }
        });

        // ---------- 3. BONUS: the claim's full lifecycle records its own history ----------
        tx.executeWithoutResult(status -> {
            Claim first = claims.findById(firstClaimId).orElseThrow();
            first.startReview();
            first.approve(new BigDecimal("2000.00"));
            first.markPaid();
            // No save() call: Hibernate saves the changes when the transaction ends
        });
        System.out.println(">>> LIFECYCLE DONE: check claim_status_history in pgAdmin");
    };
}
```

The `tx.executeWithoutResult(...)` blocks matter: lazy loading only works while a transaction keeps the database session open. Without one, part 1 throws `LazyInitializationException` instead of showing N+1.

## Expected output

The exact SQL wording varies.

### Setup: cascade

```
insert into claims (...) values (...)
insert into claim_status_history (...) values (...)
```

Only the claim was saved, yet its first history entry ("Claim submitted") was saved with it.

### Part 1: the N+1 problem

```
>>> N+1 PROBLEM: findAll()
select c1_0.id,... from claims c1_0
select p1_0.id,... from policies p1_0 where p1_0.id=?
>>>   CLM-2026-000001 -> POL-000001
select p1_0.id,... from policies p1_0 where p1_0.id=?
>>>   CLM-2026-000002 -> POL-000002
select p1_0.id,... from policies p1_0 where p1_0.id=?
>>>   CLM-2026-000003 -> POL-000003
```

4 queries for 3 claims: 1 + N. Each policy `select` appears at the moment `getPolicyNumber()` touches the lazy proxy.

### Part 2: the fix

```
>>> FIXED: findAllWithPolicy()
select c1_0.id,...,p1_0.policy_number,... from claims c1_0 join policies p1_0 on p1_0.id=c1_0.policy_id
>>>   CLM-2026-000001 -> POL-000001
>>>   CLM-2026-000002 -> POL-000002
>>>   CLM-2026-000003 -> POL-000003
```

1 query with a join, for any number of claims.

### Part 3: the lifecycle

```
select ... from claims where id=?
update claims set approved_amount=?, status=?, updated_at=? where id=?
insert into claim_status_history (...) values (...)
insert into claim_status_history (...) values (...)
insert into claim_status_history (...) values (...)
>>> LIFECYCLE DONE
```

No `save()` was called, yet Hibernate wrote the update and three history rows when the transaction ended.

## Check the history in pgAdmin

```sql
SELECT c.claim_number, h.from_status, h.to_status, h.note
FROM claim_status_history h
JOIN claims c ON c.id = h.claim_id
ORDER BY c.claim_number, h.changed_at;
```

Expected for `CLM-2026-000001`:

| from_status | to_status | note |
|---|---|---|
| *(null)* | SUBMITTED | Claim submitted |
| SUBMITTED | UNDER_REVIEW | Review started |
| UNDER_REVIEW | APPROVED | Approved for 2000.00 |
| APPROVED | PAID | Payment sent |

The other two claims have one row each.

## Clean up

```sql
DELETE FROM claims;
DELETE FROM policies;
DELETE FROM customers;
```

History rows are removed by the database's `ON DELETE CASCADE`.

## The takeaway

N+1 is invisible in code and only shows up in SQL logs. Keep relationships lazy, and load related data together with a fetch join where a use case needs it. Switching to EAGER does not fix it.