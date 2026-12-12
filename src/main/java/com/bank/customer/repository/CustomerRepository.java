package com.bank.customer.repository;

import com.bank.customer.model.Customer;
import io.reactivex.rxjava3.core.Maybe;
import org.springframework.data.repository.reactive.RxJava3CrudRepository;

public interface CustomerRepository extends RxJava3CrudRepository<Customer, String> {
    Maybe<Customer> findByDocumentNumber(String documentNumber);
}