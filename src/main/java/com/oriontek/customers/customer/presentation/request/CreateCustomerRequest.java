package com.oriontek.customers.customer.presentation.request;

import com.oriontek.customers.customer.application.command.CreateCustomerCommand;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.List;

public record CreateCustomerRequest(
        @Schema(example = "Juan") @NotBlank @Size(max = 100) String firstName,
        @Schema(example = "Pérez") @NotBlank @Size(max = 100) String lastName,
        @Schema(example = "juan.perez@example.com") @NotBlank @Email @Size(max = 150) String email,
        @Schema(example = "809-555-0101") @Size(max = 30) String phone,
        List<@Valid AddressRequest> addresses
) {

    public CreateCustomerCommand toCommand() {
        List<AddressRequest> items = addresses == null ? List.of() : addresses;
        return new CreateCustomerCommand(firstName, lastName, email, phone,
                items.stream().map(AddressRequest::toData).toList());
    }
}
