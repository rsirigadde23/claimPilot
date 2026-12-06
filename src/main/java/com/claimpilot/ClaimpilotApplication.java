package com.claimpilot;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class ClaimpilotApplication {

    public static void main(String[] args) {
        SpringApplication.run(ClaimpilotApplication.class, args);

    }

}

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
