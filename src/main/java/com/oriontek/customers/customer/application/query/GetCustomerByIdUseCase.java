package com.oriontek.customers.customer.application.query;

import com.oriontek.customers.customer.application.query.dto.CustomerResponse;
import com.oriontek.customers.customer.application.query.dto.CustomerResponseMapper;
import com.oriontek.customers.customer.domain.CustomerRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class GetCustomerByIdUseCase {

    private final CustomerRepository customerRepository;
    private final CustomerResponseMapper mapper;

    @Transactional(readOnly = true)
    public CustomerResponse execute(GetCustomerByIdQuery query) {
        log.debug("Fetching customer: customerId={}", query.customerId());
        return mapper.toResponse(customerRepository.getWithAddresses(query.customerId()));
    }
}
