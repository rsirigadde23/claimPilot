package com.claimpilot.policy;

import com.claimpilot.common.ResourceNotFoundException;
import com.claimpilot.customer.Customer;
import com.claimpilot.customer.CustomerRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PolicyServiceTest {

    @Mock
    private PolicyRepository policyRepository;       // FAKE

    @Mock
    private CustomerRepository customerRepository;   // FAKE

    private PolicyService policyService;              // REAL, the class we're testing

    @BeforeEach
    void setUp() {
        // The mapper is REAL (MapStruct's generated class): mock dependencies, not data conversion
        policyService = new PolicyService(policyRepository, customerRepository, new PolicyMapperImpl());
    }

    // ----- create -----

    @Test
    void createRejectsUnknownCustomer() {
        UUID customerId = UUID.randomUUID();
        when(customerRepository.findById(customerId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> policyService.create(customerId, validRequest()))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining(customerId.toString());

        // No policy number used up, nothing saved
        verify(policyRepository, never()).nextPolicyNumber();
        verify(policyRepository, never()).save(any());
    }

    @Test
    void createAssignsPolicyNumberAndSaves() {
        UUID customerId = UUID.randomUUID();
        when(customerRepository.findById(customerId)).thenReturn(Optional.of(aCustomer()));
        when(policyRepository.nextPolicyNumber()).thenReturn(1L);
        when(policyRepository.save(any(Policy.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        PolicyResponse response = policyService.create(customerId, validRequest());

        assertThat(response.policyNumber()).isEqualTo("POL-000001");
        assertThat(response.status()).isEqualTo(PolicyStatus.ACTIVE);
        assertThat(response.type()).isEqualTo(PolicyType.AUTO);
        verify(policyRepository).save(any(Policy.class));
    }

    // ----- getById -----

    @Test
    void getByIdReturnsThePolicy() {
        UUID id = UUID.randomUUID();
        when(policyRepository.findById(id)).thenReturn(Optional.of(aPolicy("POL-000007")));

        PolicyResponse response = policyService.getById(id);

        assertThat(response.policyNumber()).isEqualTo("POL-000007");
    }

    @Test
    void getByIdThrowsWhenPolicyMissing() {
        UUID id = UUID.randomUUID();
        when(policyRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> policyService.getById(id))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining(id.toString());
    }

    // ----- listForCustomer -----

    @Test
    void listForCustomerRejectsUnknownCustomer() {
        UUID customerId = UUID.randomUUID();
        when(customerRepository.existsById(customerId)).thenReturn(false);

        assertThatThrownBy(() -> policyService.listForCustomer(customerId))
                .isInstanceOf(ResourceNotFoundException.class);

        // Didn't even look for policies
        verify(policyRepository, never()).findByCustomerId(any());
    }

    @Test
    void listForCustomerReturnsTheirPolicies() {
        UUID customerId = UUID.randomUUID();
        when(customerRepository.existsById(customerId)).thenReturn(true);
        when(policyRepository.findByCustomerId(customerId))
                .thenReturn(List.of(aPolicy("POL-000001"), aPolicy("POL-000002")));

        List<PolicyResponse> result = policyService.listForCustomer(customerId);

        assertThat(result).extracting(PolicyResponse::policyNumber)
                .containsExactly("POL-000001", "POL-000002");
    }

    // ----- cancel -----

    @Test
    void cancelChangesStatusToCancelled() {
        UUID id = UUID.randomUUID();
        when(policyRepository.findById(id)).thenReturn(Optional.of(aPolicy("POL-000001")));

        PolicyResponse response = policyService.cancel(id);

        assertThat(response.status()).isEqualTo(PolicyStatus.CANCELLED);
    }

    @Test
    void cancelThrowsWhenPolicyMissing() {
        UUID id = UUID.randomUUID();
        when(policyRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> policyService.cancel(id))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void cancelAlreadyCancelledPolicyThrowsIllegalState() {
        // One representative case: the full matrix lives in PolicyTest
        UUID id = UUID.randomUUID();
        Policy alreadyCancelled = aPolicy("POL-000001");
        alreadyCancelled.cancel();
        when(policyRepository.findById(id)).thenReturn(Optional.of(alreadyCancelled));

        assertThatThrownBy(() -> policyService.cancel(id))
                .isInstanceOf(IllegalStateException.class);
    }

    // ----- Helpers -----

    private Customer aCustomer() {
        return new Customer("Asha", "Rao", "asha@example.com",
                "425-555-0100", LocalDate.of(1990, 5, 1));
    }

    private Policy aPolicy(String policyNumber) {
        return new Policy(aCustomer(), policyNumber, PolicyType.AUTO,
                new BigDecimal("50000.00"), new BigDecimal("500.00"),
                LocalDate.of(2027, 1, 1), LocalDate.of(2027, 12, 31));
    }

    private CreatePolicyRequest validRequest() {
        return new CreatePolicyRequest(PolicyType.AUTO, new BigDecimal("50000.00"),
                new BigDecimal("500.00"), LocalDate.of(2027, 1, 1), LocalDate.of(2027, 12, 31));
    }
}