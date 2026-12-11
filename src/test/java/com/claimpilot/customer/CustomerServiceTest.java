package com.claimpilot.customer;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CustomerServiceTest {

    @Mock
    private CustomerRepository customerRepository;   // the FAKE

    private CustomerService customerService;          // the REAL class we're testing

    @BeforeEach
    void setUp() {
        customerService = new CustomerService(customerRepository, new CustomerMapperImpl());
    }

    @Test
    void registerRejectsDuplicateEmailAndSavesNothing() {
        // Arrange: program the fake to say "this email already exists"
        when(customerRepository.existsByEmail("asha@example.com")).thenReturn(true);

        // Act + Assert: register must be refused
        assertThatThrownBy(() -> customerService.register(validRequest()))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("asha@example.com");

        // Assert: nothing was saved
        verify(customerRepository, never()).save(any());
    }

    private CreateCustomerRequest validRequest() {
        return new CreateCustomerRequest("Asha", "Rao", "Asha@Example.COM",
                "425-555-0100", LocalDate.of(1990, 5, 1));
    }
}