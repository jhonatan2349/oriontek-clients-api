package com.oriontek.customers.customer.application.command;

import com.oriontek.customers.customer.domain.Address;
import com.oriontek.customers.customer.domain.Customer;
import com.oriontek.customers.customer.domain.CustomerRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class AddAddressUseCase {

    private final CustomerRepository customerRepository;

    @Transactional
    public UUID execute(AddAddressCommand command) {
        Customer customer = customerRepository.getWithAddresses(command.customerId());
        Address address = customer.addAddress(command.address().toAddress());
        customerRepository.flush();

        log.info("Address added: customerId={}, addressId={}", customer.getId(), address.getId());
        return address.getId();
    }
}
