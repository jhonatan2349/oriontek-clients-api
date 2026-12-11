package com.oriontek.customers.customer.presentation;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import java.util.UUID;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class CustomerControllerTest extends ApiTestSupport {

    @Test
    void createsCustomerWithAddresses() throws Exception {
        mockMvc.perform(post(CUSTOMERS).contentType(MediaType.APPLICATION_JSON)
                        .content(customerJson("juan@example.com", "[%s, %s]"
                                .formatted(addressJson("Calle 1"), addressJson("Calle 2")))))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", containsString(CUSTOMERS + "/")))
                .andExpect(jsonPath("$.id").exists());
    }

    @Test
    void returnsCustomerWithItsAddresses() throws Exception {
        String id = createCustomer("juan@example.com", "[%s]".formatted(addressJson("Calle 1")));

        mockMvc.perform(get(CUSTOMERS + "/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("juan@example.com"))
                .andExpect(jsonPath("$.addresses", hasSize(1)))
                .andExpect(jsonPath("$.addresses[0].street").value("Calle 1"));
    }

    @Test
    void listsCustomersPaginated() throws Exception {
        createCustomer("maria@example.com", "[]");
        createCustomer("jose@example.com", "[]");

        mockMvc.perform(get(CUSTOMERS).param("size", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.totalElements").value(2))
                .andExpect(jsonPath("$.totalPages").value(2));
    }

    @Test
    void updatesCustomer() throws Exception {
        String id = createCustomer("pedro@example.com", "[]");

        mockMvc.perform(put(CUSTOMERS + "/{id}", id).contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"firstName": "Pedro", "lastName": "Martínez", "email": "pedro.m@example.com"}
                                """))
                .andExpect(status().isNoContent());

        mockMvc.perform(get(CUSTOMERS + "/{id}", id))
                .andExpect(jsonPath("$.lastName").value("Martínez"))
                .andExpect(jsonPath("$.email").value("pedro.m@example.com"));
    }

    @Test
    void deletesCustomer() throws Exception {
        String id = createCustomer("ana@example.com", "[%s]".formatted(addressJson("Calle 1")));

        mockMvc.perform(delete(CUSTOMERS + "/{id}", id)).andExpect(status().isNoContent());

        mockMvc.perform(get(CUSTOMERS + "/{id}", id)).andExpect(status().isNotFound());
    }

    @Test
    void rejectsDuplicateEmail() throws Exception {
        createCustomer("dup@example.com", "[]");

        mockMvc.perform(post(CUSTOMERS).contentType(MediaType.APPLICATION_JSON)
                        .content(customerJson("DUP@example.com", "[]")))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Ya existe un cliente registrado con ese email"));
    }

    @Test
    void rejectsInvalidPayload() throws Exception {
        mockMvc.perform(post(CUSTOMERS).contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"firstName": "", "lastName": "Pérez", "email": "not-an-email",
                                 "addresses": [{"street": "", "city": "Santo Domingo", "country": "RD"}]}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.firstName").exists())
                .andExpect(jsonPath("$.errors.email").exists())
                .andExpect(jsonPath("$.errors['addresses[0].street']").exists())
                .andExpect(jsonPath("$.requestId").exists());
    }

    @Test
    void returnsNotFoundWithRequestId() throws Exception {
        mockMvc.perform(get(CUSTOMERS + "/{id}", UUID.randomUUID()).header("X-Request-Id", "trace-123"))
                .andExpect(status().isNotFound())
                .andExpect(header().string("X-Request-Id", "trace-123"))
                .andExpect(jsonPath("$.requestId").value("trace-123"));
    }
}
