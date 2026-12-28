package com.claimpilot.policy;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api")
public class PolicyController {

    private final PolicyService policyService;

    public PolicyController(PolicyService policyService) {
        this.policyService = policyService;
    }

    // POST /api/customers/{customerId}/policies → 201 Created + Location header
    // (400 invalid input, 404 unknown customer: from the global handler)
    @PostMapping("/customers/{customerId}/policies")
    public ResponseEntity<PolicyResponse> create(@PathVariable UUID customerId,
                                                 @Valid @RequestBody CreatePolicyRequest request) {
        PolicyResponse created = policyService.create(customerId, request);
        return ResponseEntity
                .created(URI.create("/api/policies/" + created.id()))
                .body(created);
    }

    // GET /api/customers/{customerId}/policies → 200 with a list (may be empty)
    @GetMapping("/customers/{customerId}/policies")
    public List<PolicyResponse> listForCustomer(@PathVariable UUID customerId) {
        return policyService.listForCustomer(customerId);
    }

    // GET /api/policies/{id} → 200 (404 if unknown)
    @GetMapping("/policies/{id}")
    public PolicyResponse getById(@PathVariable UUID id) {
        return policyService.getById(id);
    }

    // POST /api/policies/{id}/cancel → 200 with the updated policy (404 unknown, 409 not ACTIVE)
    @PostMapping("/policies/{id}/cancel")
    public PolicyResponse cancel(@PathVariable UUID id) {
        return policyService.cancel(id);
    }
}