package com.oriontek.customers.customer.application.query;

import org.springframework.data.domain.Pageable;

public record GetCustomersQuery(Pageable pageable) {
}
