# Experiment 1: Dependency injection with CustomerService

**Step:** 3a · **Concepts:** dependency injection, beans, proxies, `@Bean`, `CommandLineRunner`, derived queries, email normalization

## What it shows

- Spring creates `CustomerService` and injects `CustomerRepository` into its constructor.
- Spring also injects both beans into the experiment method's parameters.
- The repository Spring hands you is a generated proxy, not a class you wrote.
- `register` checks the email rule before saving, so a duplicate never reaches the database.
- The `Customer` constructor trims and lowercases the email.

## How to run it

1. Make sure the database is running: `docker compose up -d`.
2. Paste the method below into `ClaimpilotApplication`, under `main`.
3. Add the imports: `Customer`, `CustomerRepository`, `CustomerService`, `CommandLineRunner`, `Bean`, `LocalDate`.
4. Run the app and search the console for `>>>`.
5. Delete the method afterwards and press Ctrl+Alt+O.

## The code

```java
@Bean
CommandLineRunner tryCustomerService(CustomerService customerService, CustomerRepository customers) {
    return args -> {
        System.out.println(">>> 0. Spring gave me a service of type " + customerService.getClass().getSimpleName()
                + " and a repository of type " + customers.getClass().getName());

        Customer asha = customerService.register(new Customer(
                "Asha", "Rao", "  Asha@Example.COM ", "425-555-0100", LocalDate.of(1990, 5, 1)));
        System.out.println(">>> 1. Registered " + asha.getFirstName() + " with id " + asha.getId()
                + ", email " + asha.getEmail());

        try {
            customerService.register(new Customer(
                    "Ravi", "Kumar", "asha@example.com", "425-555-0199", LocalDate.of(1988, 2, 10)));
        } catch (IllegalArgumentException e) {
            System.out.println(">>> 2. Second registration blocked: " + e.getMessage());
        }

        customers.findById(asha.getId()).ifPresent(c ->
                System.out.println(">>> 3. Loaded " + c.getFirstName() + " " + c.getLastName()
                        + ", created at " + c.getCreatedAt()));

        customers.delete(asha);
        System.out.println(">>> 4. Cleaned up. Customers left: " + customers.count());
    };
}
```

## Expected output

The exact SQL wording and proxy number vary.

```
>>> 0. Spring gave me a service of type CustomerService and a repository of type jdk.proxy2.$Proxy130

select c1_0.id from customers c1_0 where c1_0.email=? fetch first ? rows only
insert into customers (created_at,date_of_birth,email,first_name,last_name,phone,updated_at,id) values (?,?,?,?,?,?,?,?)
>>> 1. Registered Asha with id 6c1f2e3a-..., email asha@example.com

select c1_0.id from customers c1_0 where c1_0.email=? fetch first ? rows only
>>> 2. Second registration blocked: Email already registered: asha@example.com

select c1_0.id,c1_0.created_at,... from customers c1_0 where c1_0.id=?
>>> 3. Loaded Asha Rao, created at 2026-12-05T23:50:12.345Z

select c1_0.id,... from customers c1_0 where c1_0.id=?
delete from customers where id=?
select count(*) from customers c1_0
>>> 4. Cleaned up. Customers left: 0
```

## What each line proves

| Line | What it proves |
|---|---|
| 0 | Your service is a plain class you wrote; the repository is a proxy Spring generated at runtime |
| `select` before `insert` | `register` checks the email first, then saves |
| 1 | The email was stored trimmed and lowercase |
| 2 | Only a `select` ran, no `insert`: the rule stopped the duplicate before the database |
| 3 | The `Z` means UTC, which is why the time is 8 hours ahead of Pacific time |
| 4 | Spring Data runs a `select` to check the row exists, then the `delete` |

## The takeaway

Dependency injection happened twice: Spring passed the repository into `CustomerService`'s constructor, then passed both beans into this method. Data, like Asha's details, travelled through ordinary method calls. That part is not dependency injection.