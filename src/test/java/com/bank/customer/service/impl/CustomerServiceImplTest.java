package com.bank.customer.service.impl;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.bank.customer.exception.BusinessException;
import com.bank.customer.exception.NotFoundException;
import com.bank.customer.model.Customer;
import com.bank.customer.model.CustomerType;
import com.bank.customer.repository.CustomerRepository;
import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.Maybe;
import io.reactivex.rxjava3.core.Single;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/** Pruebas unitarias del servicio de clientes. */
@ExtendWith(MockitoExtension.class)
class CustomerServiceImplTest {

    @Mock
    private CustomerRepository repository;

    @InjectMocks
    private CustomerServiceImpl service;

    private Customer customer;

    @BeforeEach
    void setUp() {
        customer = Customer.builder()
                .id("1")
                .type(CustomerType.PERSONAL)
                .documentNumber("12345678")
                .fullName("Juan Perez")
                .build();
    }

    @Test
    void create_whenDocumentIsNew_savesCustomer() {
        when(repository.findByDocumentNumber("12345678")).thenReturn(Maybe.empty());
        when(repository.save(customer)).thenReturn(Single.just(customer));

        service.create(customer).test()
                .assertComplete()
                .assertValue(customer);
    }

    @Test
    void create_whenDocumentExists_returnsBusinessError() {
        when(repository.findByDocumentNumber("12345678")).thenReturn(Maybe.just(customer));

        service.create(customer).test()
                .assertError(BusinessException.class);
        verify(repository, never()).save(any());
    }

    @Test
    void findAll_returnsAllCustomers() {
        when(repository.findAll()).thenReturn(Flowable.just(customer, customer));

        service.findAll().test()
                .assertValueCount(2);
    }

    @Test
    void findById_whenExists_returnsCustomer() {
        when(repository.findById("1")).thenReturn(Maybe.just(customer));

        service.findById("1").test()
                .assertValue(customer);
    }

    @Test
    void findById_whenMissing_returnsNotFound() {
        when(repository.findById("x")).thenReturn(Maybe.empty());

        service.findById("x").test()
                .assertError(NotFoundException.class);
    }

    @Test
    void update_whenExists_keepsIdAndSavesChanges() {
        Customer changes = Customer.builder().fullName("Juan Carlos Perez").build();
        when(repository.findById("1")).thenReturn(Maybe.just(customer));
        when(repository.save(any(Customer.class)))
                .thenAnswer(invocation -> Single.just(invocation.getArgument(0)));

        service.update("1", changes).test()
                .assertValue(c -> "1".equals(c.getId())
                        && "Juan Carlos Perez".equals(c.getFullName()));
    }

    @Test
    void update_whenMissing_returnsNotFound() {
        when(repository.findById("x")).thenReturn(Maybe.empty());

        service.update("x", customer).test()
                .assertError(NotFoundException.class);
        verify(repository, never()).save(any());
    }

    @Test
    void delete_whenExists_deletesCustomer() {
        when(repository.findById("1")).thenReturn(Maybe.just(customer));
        when(repository.delete(customer)).thenReturn(Completable.complete());

        service.delete("1").test()
                .assertComplete();
        verify(repository).delete(customer);
    }

    @Test
    void delete_whenMissing_returnsNotFound() {
        when(repository.findById("x")).thenReturn(Maybe.empty());

        service.delete("x").test()
                .assertError(NotFoundException.class);
    }
}