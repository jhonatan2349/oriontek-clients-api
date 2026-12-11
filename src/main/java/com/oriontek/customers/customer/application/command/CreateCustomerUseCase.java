package com.oriontek.customers.customer.application.command;

import com.oriontek.customers.customer.domain.Customer;
import com.oriontek.customers.customer.domain.CustomerRepository;
import com.oriontek.customers.shared.exception.DuplicateResourceException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class CreateCustomerUseCase {

    private final CustomerRepository customerRepository;

    @Transactional
    public UUID execute(CreateCustomerCommand command) {
        if (customerRepository.existsByEmailIgnoreCase(command.email().trim())) {
            throw new DuplicateResourceException("Ya existe un cliente registrado con ese email");
        }

        Customer customer = Customer.builder()
                .firstName(command.firstName())
                .lastName(command.lastName())
                .email(command.email())
                .phone(command.phone())
                .build();
        command.addresses().forEach(address -> customer.addAddress(address.toAddress()));

        UUID customerId = customerRepository.save(customer).getId();
        log.info("Customer created: customerId={}, addresses={}", customerId, command.addresses().size());
        return customerId;
    }
}
