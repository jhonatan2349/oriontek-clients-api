package com.oriontek.customers.customer.presentation;

import com.oriontek.customers.customer.application.command.CreateCustomerUseCase;
import com.oriontek.customers.customer.application.command.DeleteCustomerCommand;
import com.oriontek.customers.customer.application.command.DeleteCustomerUseCase;
import com.oriontek.customers.customer.application.command.UpdateCustomerUseCase;
import com.oriontek.customers.customer.application.query.GetCustomerByIdQuery;
import com.oriontek.customers.customer.application.query.GetCustomerByIdUseCase;
import com.oriontek.customers.customer.application.query.GetCustomersQuery;
import com.oriontek.customers.customer.application.query.GetCustomersUseCase;
import com.oriontek.customers.customer.application.query.dto.CustomerResponse;
import com.oriontek.customers.customer.presentation.request.CreateCustomerRequest;
import com.oriontek.customers.customer.presentation.request.UpdateCustomerRequest;
import com.oriontek.customers.shared.response.IdResponse;
import com.oriontek.customers.shared.response.PageResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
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
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/customers")
@RequiredArgsConstructor
@Tag(name = "Clientes")
public class CustomerController {

    private final CreateCustomerUseCase createCustomer;
    private final UpdateCustomerUseCase updateCustomer;
    private final DeleteCustomerUseCase deleteCustomer;
    private final GetCustomerByIdUseCase getCustomerById;
    private final GetCustomersUseCase getCustomers;

    @PostMapping
    @Operation(summary = "Crear un cliente, opcionalmente con sus direcciones")
    public ResponseEntity<IdResponse> create(@Valid @RequestBody CreateCustomerRequest request) {
        UUID id = createCustomer.execute(request.toCommand());
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(id)
                .toUri();
        return ResponseEntity.created(location).body(new IdResponse(id));
    }

    @GetMapping
    @Operation(summary = "Listar clientes paginados")
    public PageResponse<CustomerResponse> findAll(
            @ParameterObject @PageableDefault(sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        return PageResponse.from(getCustomers.execute(new GetCustomersQuery(pageable)));
    }

    @GetMapping("/{customerId}")
    @Operation(summary = "Obtener un cliente con sus direcciones")
    public CustomerResponse findById(@PathVariable UUID customerId) {
        return getCustomerById.execute(new GetCustomerByIdQuery(customerId));
    }

    @PutMapping("/{customerId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Actualizar los datos de un cliente")
    public void update(@PathVariable UUID customerId, @Valid @RequestBody UpdateCustomerRequest request) {
        updateCustomer.execute(request.toCommand(customerId));
    }

    @DeleteMapping("/{customerId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Eliminar un cliente y sus direcciones")
    public void delete(@PathVariable UUID customerId) {
        deleteCustomer.execute(new DeleteCustomerCommand(customerId));
    }
}
