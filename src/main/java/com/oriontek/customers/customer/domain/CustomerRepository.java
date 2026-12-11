package com.oriontek.customers.customer.domain;

import com.oriontek.customers.shared.exception.ResourceNotFoundException;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface CustomerRepository extends JpaRepository<Customer, UUID> {

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCaseAndIdNot(String email, UUID id);

    @EntityGraph(attributePaths = "addresses")
    Optional<Customer> findWithAddressesById(UUID id);

    default Customer getWithAddresses(UUID id) {
        return findWithAddressesById(id)
                .orElseThrow(() -> new ResourceNotFoundException("No existe un cliente con id '%s'".formatted(id)));
    }
}
