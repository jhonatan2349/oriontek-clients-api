package com.oriontek.customers.customer.application.command;

import com.oriontek.customers.customer.domain.Customer;
import com.oriontek.customers.customer.domain.CustomerRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class DeleteCustomerUseCase {

    private final CustomerRepository customerRepository;

    @Transactional
    public void execute(DeleteCustomerCommand command) {
        Customer customer = customerRepository.getWithAddresses(command.customerId());
        customerRepository.delete(customer);
        log.info("Customer deleted: customerId={}, addressesRemoved={}", customer.getId(), customer.getAddresses().size());
    }
}
