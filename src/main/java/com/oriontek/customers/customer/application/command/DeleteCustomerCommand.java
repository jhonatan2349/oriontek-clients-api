package com.oriontek.customers.customer.application.command;

import java.util.UUID;

public record DeleteCustomerCommand(UUID customerId) {
}
