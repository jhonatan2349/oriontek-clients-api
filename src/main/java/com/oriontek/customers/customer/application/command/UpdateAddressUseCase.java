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
public class UpdateAddressUseCase {

    private final CustomerRepository customerRepository;

    @Transactional
    public void execute(UpdateAddressCommand command) {
        Customer customer = customerRepository.getWithAddresses(command.customerId());
        Address address = customer.getAddress(command.addressId());
        AddressData data = command.address();

        address.update(data.street(), data.city(), data.province(), data.postalCode(), data.country());
        log.info("Address updated: customerId={}, addressId={}", customer.getId(), address.getId());
    }
}
