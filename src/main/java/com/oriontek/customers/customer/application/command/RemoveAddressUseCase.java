package com.oriontek.customers.customer.application.command;

import com.oriontek.customers.customer.domain.Address;
import com.oriontek.customers.customer.domain.Customer;
import com.oriontek.customers.customer.domain.CustomerRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class RemoveAddressUseCase {

    private final CustomerRepository customerRepository;

    @Transactional
    public void execute(RemoveAddressCommand command) {
        Customer customer = customerRepository.getWithAddresses(command.customerId());
        Address address = customer.getAddress(command.addressId());
        customer.removeAddress(address);
        log.info("Address removed: customerId={}, addressId={}", customer.getId(), command.addressId());
    }
}
