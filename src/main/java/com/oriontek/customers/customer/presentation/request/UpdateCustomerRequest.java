package com.oriontek.customers.customer.presentation.request;

import com.oriontek.customers.customer.application.command.UpdateCustomerCommand;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record UpdateCustomerRequest(
        @Schema(example = "Juan") @NotBlank @Size(max = 100) String firstName,
        @Schema(example = "Pérez") @NotBlank @Size(max = 100) String lastName,
        @Schema(example = "juan.perez@example.com") @NotBlank @Email @Size(max = 150) String email,
        @Schema(example = "809-555-0101") @Size(max = 30) String phone
) {

    public UpdateCustomerCommand toCommand(UUID customerId) {
        return new UpdateCustomerCommand(customerId, firstName, lastName, email, phone);
    }
}
