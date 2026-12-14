package com.bank.customer.service;

import com.bank.customer.model.Customer;
import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.Single;

public interface CustomerService {
    Single<Customer> create(Customer customer);

    Flowable<Customer> findAll();

    Single<Customer> findById(String id);

    Single<Customer> update(String id, Customer customer);

    Completable delete(String id);
}