package com.claimpilot.customer;

import jakarta.validation.constraints.*;

import java.time.LocalDate;

public record CreateCustomerRequest(
        @NotBlank(message = "First Name is required")
        @Size(max=100,message = "First Name must be at most 100 characters")
        String firstName,

        @NotBlank(message = "Last Name is required")
        @Size(max=100,message = "Last Name must be at most 100 characters")
        String lastName,

        @NotBlank(message = "Email is required")
        @Email(message = "Email must be a valid email address")
        @Size(max=255,message = "Email must be at most 255 characters")
        String email,

        @NotBlank(message = "Phone number required")
        @Size(max=20,message = "Phone must be at most {max} characters")
        String phone,

        @NotNull(message = "Date of Birth is required")
        @Past(message = "Date of Birth should be past dates not future dates")
        LocalDate dateOfBirth) {

}
