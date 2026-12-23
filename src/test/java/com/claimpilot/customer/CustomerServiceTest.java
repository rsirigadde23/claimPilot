package com.claimpilot.customer;

import com.claimpilot.common.DuplicateResourceException;
import com.claimpilot.common.ResourceNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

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
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessageContaining("asha@example.com");

        // Assert: nothing was saved
        verify(customerRepository, never()).save(any());
    }

    @Test
    void registerSavesNewCustomerWithLowercaseEmail() {
        // Arrange: the email is new, and save() returns what it's given
        when(customerRepository.existsByEmail("asha@example.com")).thenReturn(false);
        when(customerRepository.save(any(Customer.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        CustomerResponse response = customerService.register(validRequest());

        // Assert: the response is correct, and save() was called
        assertThat(response.email()).isEqualTo("asha@example.com");
        assertThat(response.firstName()).isEqualTo("Asha");
        verify(customerRepository).save(any(Customer.class));
    }

    @Test
    void getByIdMapsFoundCustomer(){
        UUID id  = UUID.randomUUID();
        Customer customer = new Customer("rush","sai","sai@gmail.com","123-244-3333", LocalDate.of(2000,12,1));
        // YOU: program the fake so that findById(id) returns Optional.of(customer)
        when(customerRepository.findById(id)).thenReturn(Optional.of(customer));

        //ACT
        CustomerResponse result = customerService.getById(id);

        //ASSERT
        assertThat(result.email()).isEqualTo("sai@gmail.com");

        //Act
//        Optional<CustomerResponse> result = customerService.findById(id);
//        assertThat(result).isPresent();
//        assertThat(result.get().email()).isEqualTo("sai@gmail.com");
    }

    @Test
    void getByIdThrowsWhenCustomerMissing() {
        // Arrange
        UUID id = UUID.randomUUID();
        when(customerRepository.findById(id)).thenReturn(Optional.empty());

        // Act + Assert
        assertThatThrownBy(() -> customerService.getById(id))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining(id.toString());
    }

    private CreateCustomerRequest validRequest() {
        return new CreateCustomerRequest("Asha", "Rao", "Asha@Example.COM",
                "425-555-0100", LocalDate.of(1990, 5, 1));
    }
}