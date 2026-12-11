package com.oriontek.customers.customer.presentation;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class AddressControllerTest extends ApiTestSupport {

    @Test
    void addsAndListsAddresses() throws Exception {
        String customerId = createCustomer("ana@example.com", "[]");
        createAddress(customerId, "Calle 1");
        createAddress(customerId, "Calle 2");

        mockMvc.perform(get(CUSTOMERS + "/{id}/addresses", customerId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].street").value("Calle 1"))
                .andExpect(jsonPath("$[1].street").value("Calle 2"));
    }

    @Test
    void updatesAddress() throws Exception {
        String customerId = createCustomer("ana@example.com", "[]");
        String addressId = createAddress(customerId, "Calle 1");

        mockMvc.perform(put(CUSTOMERS + "/{id}/addresses/{addressId}", customerId, addressId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"street": "Calle 1 #5", "city": "La Vega", "country": "República Dominicana"}
                                """))
                .andExpect(status().isNoContent());

        mockMvc.perform(get(CUSTOMERS + "/{id}/addresses", customerId))
                .andExpect(jsonPath("$[0].street").value("Calle 1 #5"))
                .andExpect(jsonPath("$[0].city").value("La Vega"));
    }

    @Test
    void removesAddress() throws Exception {
        String customerId = createCustomer("ana@example.com", "[]");
        String addressId = createAddress(customerId, "Calle 1");

        mockMvc.perform(delete(CUSTOMERS + "/{id}/addresses/{addressId}", customerId, addressId))
                .andExpect(status().isNoContent());

        mockMvc.perform(get(CUSTOMERS + "/{id}/addresses", customerId))
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void returnsNotFoundForAddressOfAnotherCustomer() throws Exception {
        String owner = createCustomer("owner@example.com", "[]");
        String other = createCustomer("other@example.com", "[]");
        String addressId = createAddress(owner, "Calle 1");

        mockMvc.perform(delete(CUSTOMERS + "/{id}/addresses/{addressId}", other, addressId))
                .andExpect(status().isNotFound());
    }
}
