package com.oriontek.customers.customer.presentation;

import com.jayway.jsonpath.JsonPath;
import com.oriontek.customers.TestcontainersConfiguration;
import com.oriontek.customers.customer.domain.CustomerRepository;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
abstract class ApiTestSupport {

    static final String CUSTOMERS = "/api/v1/customers";

    @Autowired
    MockMvc mockMvc;

    @Autowired
    CustomerRepository customerRepository;

    @BeforeEach
    void cleanDatabase() {
        customerRepository.deleteAll();
    }

    String createCustomer(String email, String addressesJson) throws Exception {
        String response = mockMvc.perform(post(CUSTOMERS).contentType(MediaType.APPLICATION_JSON)
                        .content(customerJson(email, addressesJson)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(response, "$.id");
    }

    String createAddress(String customerId, String street) throws Exception {
        String response = mockMvc.perform(post(CUSTOMERS + "/{id}/addresses", customerId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(addressJson(street)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(response, "$.id");
    }

    static String customerJson(String email, String addressesJson) {
        return """
                {"firstName": "Juan", "lastName": "Pérez", "email": "%s", "phone": "809-555-0101", "addresses": %s}
                """.formatted(email, addressesJson);
    }

    static String addressJson(String street) {
        return """
                {"street": "%s", "city": "Santo Domingo", "country": "República Dominicana"}
                """.formatted(street);
    }
}
