package com.oriontek.customers.customer.application.command;

import com.oriontek.customers.customer.domain.Customer;
import com.oriontek.customers.customer.domain.CustomerRepository;
import com.oriontek.customers.shared.exception.DuplicateResourceException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class UpdateCustomerUseCase {

    private final CustomerRepository customerRepository;

    @Transactional
    public void execute(UpdateCustomerCommand command) {
        Customer customer = customerRepository.getWithAddresses(command.customerId());
        if (customerRepository.existsByEmailIgnoreCaseAndIdNot(command.email().trim(), customer.getId())) {
            throw new DuplicateResourceException("Ya existe un cliente registrado con ese email");
        }

        customer.updateDetails(command.firstName(), command.lastName(), command.email(), command.phone());
        log.info("Customer updated: customerId={}", customer.getId());
    }
}
