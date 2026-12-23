package com.claimpilot.customer;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;
import com.claimpilot.common.DuplicateResourceException;
import com.claimpilot.common.ResourceNotFoundException;
@Service    // 1. Label it, so Spring creates it (a bean)
public class CustomerService {

    // 2. Declare an empty shelf for each dependency (now there are TWO)
    private final CustomerRepository customerRepository;
    private final CustomerMapper customerMapper;     // NEW: converts entity → response DTO

    // ← DEPENDENCY INJECTION happens here:
    //   Spring calls this constructor and passes in BOTH beans
    //   (the repository Spring Data generated, and the mapper MapStruct generated)
    public CustomerService(CustomerRepository customerRepository,
                           CustomerMapper customerMapper) {   // 3. Constructor: same name as the class
        this.customerRepository = customerRepository;         //    receives each dependency
        this.customerMapper = customerMapper;                 //    and puts it on its shelf
    }

    // 4. Business methods
    // NEW: takes the request DTO and returns the response DTO, so entities never leave the service
    @Transactional   // the check and the save happen in ONE transaction: all or nothing
    public CustomerResponse register(CreateCustomerRequest request) {
        // Build the entity FIRST: its constructor normalizes the email (trim + lowercase)
        Customer customer = new Customer(
                request.firstName(),       // record accessors have no "get" prefix
                request.lastName(),
                request.email(),
                request.phone(),
                request.dateOfBirth());

        // Business rule: check the NORMALIZED email
        if (customerRepository.existsByEmail(customer.getEmail())) {
//            throw new IllegalArgumentException("Email already registered: " + customer.getEmail());
            // before:

// after:
            throw new DuplicateResourceException("Email already registered: " + customer.getEmail());
        }


        Customer saved = customerRepository.save(customer);
        return customerMapper.toResponse(saved);   // entity → DTO, inside the transaction
    }

    @Transactional(readOnly = true)
    public CustomerResponse getById(UUID id) {
        return customerRepository.findById(id)
                .map(customerMapper::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("Customer", id));
    }
}