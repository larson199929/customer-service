package com.bank.customer.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

import com.bank.customer.exception.BusinessException;
import com.bank.customer.exception.NotFoundException;
import com.bank.customer.model.Customer;
import com.bank.customer.model.CustomerProfile;
import com.bank.customer.model.CustomerType;
import com.bank.customer.model.DocumentType;
import com.bank.customer.service.CustomerService;
import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.Single;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.WebFluxTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.reactive.server.WebTestClient;

/** Pruebas del controlador REST de clientes. */
@WebFluxTest(CustomerController.class)
class CustomerControllerTest {

    private static final String VALID_BODY = """
      {"type":"PERSONAL","documentType":"DNI","documentNumber":"12345678",
       "fullName":"Juan Perez","email":"juan@ejemplo.com"}
      """;

    @Autowired
    private WebTestClient webTestClient;

    @MockitoBean
    private CustomerService service;

    private Customer saved() {
        return Customer.builder()
                .id("1")
                .type(CustomerType.PERSONAL)
                .profile(CustomerProfile.STANDARD)
                .documentType(DocumentType.DNI)
                .documentNumber("12345678")
                .fullName("Juan Perez")
                .build();
    }

    @Test
    void create_whenValid_returns201() {
        when(service.create(any(Customer.class))).thenReturn(Single.just(saved()));

        webTestClient.post().uri("/api/v1/customers")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(VALID_BODY)
                .exchange()
                .expectStatus().isCreated()
                .expectBody().jsonPath("$.id").isEqualTo("1");
    }

    @Test
    void create_whenMissingFields_returns400() {
        webTestClient.post().uri("/api/v1/customers")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("{\"type\":\"PERSONAL\"}")
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody().jsonPath("$.code").isEqualTo("VALIDATION_ERROR");
    }

    @Test
    void create_whenDuplicate_returns400WithCode() {
        when(service.create(any(Customer.class))).thenReturn(Single.error(
                new BusinessException("CUSTOMER_ALREADY_EXISTS", "Ya existe")));

        webTestClient.post().uri("/api/v1/customers")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(VALID_BODY)
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody().jsonPath("$.code").isEqualTo("CUSTOMER_ALREADY_EXISTS");
    }

    @Test
    void findAll_returns200WithList() {
        when(service.findAll()).thenReturn(Flowable.just(saved()));

        webTestClient.get().uri("/api/v1/customers")
                .exchange()
                .expectStatus().isOk()
                .expectBody().jsonPath("$[0].id").isEqualTo("1");
    }

    @Test
    void findById_whenMissing_returns404() {
        when(service.findById("x")).thenReturn(Single.error(new NotFoundException("No existe")));

        webTestClient.get().uri("/api/v1/customers/x")
                .exchange()
                .expectStatus().isNotFound()
                .expectBody().jsonPath("$.code").isEqualTo("NOT_FOUND");
    }

    @Test
    void update_whenValid_returns200() {
        when(service.update(eq("1"), any(Customer.class))).thenReturn(Single.just(saved()));

        webTestClient.put().uri("/api/v1/customers/1")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(VALID_BODY)
                .exchange()
                .expectStatus().isOk();
    }

    @Test
    void delete_returns204() {
        when(service.delete("1")).thenReturn(Completable.complete());

        webTestClient.delete().uri("/api/v1/customers/1")
                .exchange()
                .expectStatus().isNoContent();
    }
}