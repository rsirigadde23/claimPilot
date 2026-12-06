package com.claimpilot.customer;

import org.springframework.stereotype.Service;

@Service    //1.label it so spring create it
public class CustomerService {
    //2. Declare an empty shelf for each dependency
    private final CustomerRepository customerRepository;

    //← DEPENDENCY INJECTION happens here:
    //   Spring calls this constructor and
    //   passes the repository in
    public CustomerService(CustomerRepository customerRepository){ //3. constructor same name as the class
        this.customerRepository = customerRepository;//receives the dependency, puts it on the shlef
    }

    public Customer register(Customer customer){ //write the business needs
        if(customerRepository.existsByEmail(customer.getEmail())){
            throw new IllegalArgumentException("Email already registered"+customer.getEmail());
        }
        return customerRepository.save(customer);
    }
}
