package com.oriontek.customers.customer.application.command;

import java.util.UUID;

public record UpdateAddressCommand(UUID customerId, UUID addressId, AddressData address) {
}
