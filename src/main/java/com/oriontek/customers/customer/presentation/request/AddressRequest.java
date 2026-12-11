package com.oriontek.customers.customer.presentation.request;

import com.oriontek.customers.customer.application.command.AddressData;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AddressRequest(
        @Schema(example = "Av. Winston Churchill #25") @NotBlank @Size(max = 200) String street,
        @Schema(example = "Santo Domingo") @NotBlank @Size(max = 100) String city,
        @Schema(example = "Distrito Nacional") @Size(max = 100) String province,
        @Schema(example = "10148") @Size(max = 20) String postalCode,
        @Schema(example = "República Dominicana") @NotBlank @Size(max = 100) String country
) {

    public AddressData toData() {
        return new AddressData(street, city, province, postalCode, country);
    }
}
