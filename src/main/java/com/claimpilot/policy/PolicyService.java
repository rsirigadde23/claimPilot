package com.claimpilot.policy;

import com.claimpilot.common.ResourceNotFoundException;
import com.claimpilot.customer.Customer;
import com.claimpilot.customer.CustomerRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class PolicyService {

    private final PolicyRepository policyRepository;
    private final CustomerRepository customerRepository;
    private final PolicyMapper policyMapper;

    // Spring injects all three beans here (dependency injection)
    public PolicyService(PolicyRepository policyRepository,
                         CustomerRepository customerRepository,
                         PolicyMapper policyMapper) {
        this.policyRepository = policyRepository;
        this.customerRepository = customerRepository;
        this.policyMapper = policyMapper;
    }

    @Transactional   // all steps in ONE transaction: all or nothing
    public PolicyResponse create(UUID customerId, CreatePolicyRequest request) {
        // 1. The customer must exist (404 otherwise), checked BEFORE using up a number
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer", customerId));

        // 2. The server generates the business key from the database sequence
        String policyNumber = "POL-%06d".formatted(policyRepository.nextPolicyNumber());

        // 3. The constructor runs the guards (invalid values → IllegalArgumentException)
        Policy policy = new Policy(customer, policyNumber, request.type(),
                request.coverageLimit(), request.deductible(),
                request.startDate(), request.endDate());

        // 4. Save, then 5. map the entity to the response DTO
        return policyMapper.toResponse(policyRepository.save(policy));
    }

    @Transactional(readOnly = true)
    public PolicyResponse getById(UUID id) {
        // get… = the value, or an exception (never "maybe")
        return policyRepository.findById(id)
                .map(policyMapper::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("Policy", id));
    }

    @Transactional(readOnly = true)
    public List<PolicyResponse> listForCustomer(UUID customerId) {
        // Unknown customer → 404; a real customer with no policies → []
        if (!customerRepository.existsById(customerId)) {
            throw new ResourceNotFoundException("Customer", customerId);
        }
        return policyMapper.toResponses(policyRepository.findByCustomerId(customerId));
    }

    @Transactional
    public PolicyResponse cancel(UUID id) {
        Policy policy = policyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Policy", id));

        policy.cancel();   // the ENTITY enforces "only ACTIVE" (IllegalStateException otherwise)

        // No save(): the policy is managed, so dirty checking writes the UPDATE at commit
        return policyMapper.toResponse(policy);
    }
}