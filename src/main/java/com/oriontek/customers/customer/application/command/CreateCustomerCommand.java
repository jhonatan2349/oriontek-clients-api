package com.oriontek.customers.customer.application.command;

import java.util.List;

public record CreateCustomerCommand(
        String firstName,
        String lastName,
        String email,
        String phone,
        List<AddressData> addresses
) {

    public CreateCustomerCommand {
        addresses = addresses == null ? List.of() : List.copyOf(addresses);
    }
}
