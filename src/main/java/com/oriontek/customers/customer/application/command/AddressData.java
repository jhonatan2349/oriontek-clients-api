package com.oriontek.customers.customer.application.command;

import com.oriontek.customers.customer.domain.Address;

public record AddressData(String street, String city, String province, String postalCode, String country) {

    public Address toAddress() {
        return Address.builder()
                .street(street)
                .city(city)
                .province(province)
                .postalCode(postalCode)
                .country(country)
                .build();
    }
}
