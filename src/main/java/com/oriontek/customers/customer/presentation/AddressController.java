package com.oriontek.customers.customer.presentation;

import com.oriontek.customers.customer.application.command.AddAddressCommand;
import com.oriontek.customers.customer.application.command.AddAddressUseCase;
import com.oriontek.customers.customer.application.command.RemoveAddressCommand;
import com.oriontek.customers.customer.application.command.RemoveAddressUseCase;
import com.oriontek.customers.customer.application.command.UpdateAddressCommand;
import com.oriontek.customers.customer.application.command.UpdateAddressUseCase;
import com.oriontek.customers.customer.application.query.GetCustomerAddressesQuery;
import com.oriontek.customers.customer.application.query.GetCustomerAddressesUseCase;
import com.oriontek.customers.customer.application.query.dto.AddressResponse;
import com.oriontek.customers.customer.presentation.request.AddressRequest;
import com.oriontek.customers.shared.response.IdResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/customers/{customerId}/addresses")
@RequiredArgsConstructor
@Tag(name = "Direcciones")
public class AddressController {

    private final AddAddressUseCase addAddress;
    private final UpdateAddressUseCase updateAddress;
    private final RemoveAddressUseCase removeAddress;
    private final GetCustomerAddressesUseCase getCustomerAddresses;

    @PostMapping
    @Operation(summary = "Agregar una dirección a un cliente")
    public ResponseEntity<IdResponse> add(@PathVariable UUID customerId, @Valid @RequestBody AddressRequest request) {
        UUID id = addAddress.execute(new AddAddressCommand(customerId, request.toData()));
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(id)
                .toUri();
        return ResponseEntity.created(location).body(new IdResponse(id));
    }

    @GetMapping
    @Operation(summary = "Listar las direcciones de un cliente")
    public List<AddressResponse> findAll(@PathVariable UUID customerId) {
        return getCustomerAddresses.execute(new GetCustomerAddressesQuery(customerId));
    }

    @PutMapping("/{addressId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Actualizar una dirección")
    public void update(@PathVariable UUID customerId, @PathVariable UUID addressId,
                       @Valid @RequestBody AddressRequest request) {
        updateAddress.execute(new UpdateAddressCommand(customerId, addressId, request.toData()));
    }

    @DeleteMapping("/{addressId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Eliminar una dirección")
    public void remove(@PathVariable UUID customerId, @PathVariable UUID addressId) {
        removeAddress.execute(new RemoveAddressCommand(customerId, addressId));
    }
}
