package com.oriontek.customers.customer.application.query;

import com.oriontek.customers.customer.application.query.dto.CustomerResponse;
import com.oriontek.customers.customer.application.query.dto.CustomerResponseMapper;
import com.oriontek.customers.customer.domain.CustomerRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class GetCustomersUseCase {

    private final CustomerRepository customerRepository;
    private final CustomerResponseMapper mapper;

    @Transactional(readOnly = true)
    public Page<CustomerResponse> execute(GetCustomersQuery query) {
        log.debug("Listing customers: page={}, size={}", query.pageable().getPageNumber(), query.pageable().getPageSize());
        return customerRepository.findAll(query.pageable()).map(mapper::toResponse);
    }
}
