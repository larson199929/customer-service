package com.bank.customer.controller;

import com.bank.customer.dto.CustomerRequest;
import com.bank.customer.dto.CustomerResponse;
import com.bank.customer.mapper.CustomerMapper;
import com.bank.customer.service.CustomerService;
import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.Single;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/customers")
@RequiredArgsConstructor
public class CustomerController {

    private final CustomerService service;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Single<CustomerResponse> create(@Valid @RequestBody CustomerRequest request) {
        return service.create(CustomerMapper.toEntity(request)).map(CustomerMapper::toResponse);
    }

    @GetMapping
    public Flowable<CustomerResponse> findAll() {
        return service.findAll().map(CustomerMapper::toResponse);
    }

    @GetMapping("/{id}")
    public Single<CustomerResponse> findById(@PathVariable String id) {
        return service.findById(id).map(CustomerMapper::toResponse);
    }

    @PutMapping("/{id}")
    public Single<CustomerResponse> update(@PathVariable String id,
                                           @Valid @RequestBody CustomerRequest request) {
        return service.update(id, CustomerMapper.toEntity(request)).map(CustomerMapper::toResponse);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public Completable delete(@PathVariable String id) {
        return service.delete(id);
    }
}