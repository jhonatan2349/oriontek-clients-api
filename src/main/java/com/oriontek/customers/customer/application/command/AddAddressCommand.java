package com.oriontek.customers.customer.application.command;

import java.util.UUID;

public record AddAddressCommand(UUID customerId, AddressData address) {
}
