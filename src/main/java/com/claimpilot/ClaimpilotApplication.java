package com.claimpilot;

import com.claimpilot.claim.Claim;
import com.claimpilot.claim.ClaimRepository;
import com.claimpilot.customer.Customer;
import com.claimpilot.customer.CustomerService;
import com.claimpilot.policy.Policy;
import com.claimpilot.policy.PolicyRepository;
import com.claimpilot.policy.PolicyType;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.transaction.support.TransactionTemplate;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@SpringBootApplication
public class ClaimpilotApplication {

    public static void main(String[] args) {
        SpringApplication.run(ClaimpilotApplication.class, args);

    }}
    // TEMPORARY EXPERIMENT: delete when done
//    @Bean
//    CommandLineRunner nPlusOneDemo(CustomerService customerService,
//                                   PolicyRepository policies,
//                                   ClaimRepository claims,
//                                   TransactionTemplate tx) {
//        return args -> {
//            // ---------- SETUP: 1 customer, 3 policies, 1 claim on each ----------
//            Customer asha = customerService.register(new Customer(
//                    "Asha", "Rao", "asha@example.com", "425-555-0100", LocalDate.of(1990, 5, 1)));
//
//            List<Claim> saved = new ArrayList<>();
//            for (int i = 1; i <= 3; i++) {
//                Policy policy = policies.save(new Policy(asha, "POL-00000" + i, PolicyType.AUTO,
//                        new BigDecimal("10000.00"), new BigDecimal("500.00"),
//                        LocalDate.of(2026, 1, 1), LocalDate.of(2027, 1, 1)));
//                saved.add(claims.save(new Claim(policy, "CLM-2026-00000" + i,
//                        LocalDate.of(2026, 11, 20), "Test claim " + i, new BigDecimal("2500.00"))));
//            }
//            UUID firstClaimId = saved.get(0).getId();
//            System.out.println(">>> SETUP DONE: 3 policies, 3 claims");
//
//            // ---------- 1. THE PROBLEM: findAll(), then touch each claim's policy ----------
//            System.out.println(">>> N+1 PROBLEM: findAll()");
//            tx.executeWithoutResult(status -> {
//                for (Claim c : claims.findAll()) {
//                    System.out.println(">>>   " + c.getClaimNumber() + " -> " + c.getPolicy().getPolicyNumber());
//                }
//            });
//
//            // ---------- 2. THE FIX: load claims and policies together ----------
//            System.out.println(">>> FIXED: findAllWithPolicy()");
//            tx.executeWithoutResult(status -> {
//                for (Claim c : claims.findAllWithPolicy()) {
//                    System.out.println(">>>   " + c.getClaimNumber() + " -> " + c.getPolicy().getPolicyNumber());
//                }
//            });
//
//            // ---------- 3. BONUS: the claim's full lifecycle records its own history ----------
//            tx.executeWithoutResult(status -> {
//                Claim first = claims.findById(firstClaimId).orElseThrow();
//                first.startReview();
//                first.approve(new BigDecimal("2000.00"));
//                first.markPaid();
//                // No save() call: Hibernate saves the changes itself when the transaction ends
//            });
//            System.out.println(">>> LIFECYCLE DONE: check claim_status_history in pgAdmin");
//        };
//    }




//package com.claimpilot;
//
//import com.claimpilot.customer.Customer;
//import com.claimpilot.customer.CustomerRepository;
//import com.claimpilot.customer.CustomerService;
//import org.springframework.boot.CommandLineRunner;
//import org.springframework.boot.SpringApplication;
//import org.springframework.boot.autoconfigure.SpringBootApplication;
//import org.springframework.context.annotation.Bean;
//
//import java.time.LocalDate;
//
//@SpringBootApplication
//public class ClaimpilotApplication {
//    public static void main(String[] args) {
//        SpringApplication.run(ClaimpilotApplication.class, args);
//    }
//    // TEMPORARY EXPERIMENT: delete this method when done
//    @Bean
//    CommandLineRunner tryCustomerService(CustomerService customerService, CustomerRepository customers) {
//        return args -> {
//            System.out.println(">>> 0. Spring gave me a service of type " + customerService.getClass().getSimpleName()
//                    + " and a repository of type " + customers.getClass().getName());
//
//            Customer asha = customerService.register(new Customer(
//                    "Asha", "Rao", "  Asha@Example.COM ", "425-555-0100", LocalDate.of(1990, 5, 1)));
//            System.out.println(">>> 1. Registered " + asha.getFirstName() + " with id " + asha.getId()
//                    + ", email " + asha.getEmail());
//
//            try {
//                customerService.register(new Customer(
//                        "Ravi", "Kumar", "asha@example.com", "425-555-0199", LocalDate.of(1988, 2, 10)));
//            } catch (IllegalArgumentException e) {
//                System.out.println(">>> 2. Second registration blocked: " + e.getMessage());
//            }
//
//            customers.findById(asha.getId()).ifPresent(c ->
//                    System.out.println(">>> 3. Loaded " + c.getFirstName() + " " + c.getLastName()
//                            + ", created at " + c.getCreatedAt()));
//
//            customers.delete(asha);
//            System.out.println(">>> 4. Cleaned up. Customers left: " + customers.count());
//        };
//    }
//}
