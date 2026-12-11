package com.oriontek.customers.customer.application.query.dto;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record CustomerResponse(
        UUID id,
        String firstName,
        String lastName,
        String email,
        String phone,
        List<AddressResponse> addresses,
        Instant createdAt,
        Instant updatedAt
) {
}
