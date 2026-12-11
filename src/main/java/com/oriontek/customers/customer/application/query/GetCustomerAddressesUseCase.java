package com.oriontek.customers.customer.application.query;

import com.oriontek.customers.customer.application.query.dto.AddressResponse;
import com.oriontek.customers.customer.application.query.dto.CustomerResponseMapper;
import com.oriontek.customers.customer.domain.CustomerRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class GetCustomerAddressesUseCase {

    private final CustomerRepository customerRepository;
    private final CustomerResponseMapper mapper;

    @Transactional(readOnly = true)
    public List<AddressResponse> execute(GetCustomerAddressesQuery query) {
        log.debug("Fetching addresses: customerId={}", query.customerId());
        return mapper.toResponses(customerRepository.getWithAddresses(query.customerId()).getAddresses());
    }
}
