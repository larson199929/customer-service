package com.bank.customer.service.impl;

import com.bank.customer.exception.BusinessException;
import com.bank.customer.exception.NotFoundException;
import com.bank.customer.model.Customer;
import com.bank.customer.repository.CustomerRepository;
import com.bank.customer.service.CustomerService;
import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.Single;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class CustomerServiceImpl implements CustomerService {

    private final CustomerRepository repository;

    @Override
    public Single<Customer> create(Customer customer) {
        return repository.findByDocumentNumber(customer.getDocumentNumber())
                .isEmpty()
                .flatMap(isNew -> isNew
                        ? repository.save(customer)
                        : Single.<Customer>error(new BusinessException("CUSTOMER_ALREADY_EXISTS",
                        "Ya existe un cliente con documento " + customer.getDocumentNumber())))
                .doOnSuccess(c -> log.info("Cliente creado id={}", c.getId()));
    }

    @Override
    public Flowable<Customer> findAll() {
        return repository.findAll();
    }

    @Override
    public Single<Customer> findById(String id) {
        return repository.findById(id)
                .switchIfEmpty(Single.error(new NotFoundException("Cliente no encontrado: " + id)));
    }

    @Override
    public Single<Customer> update(String id, Customer customer) {
        return findById(id)
                .map(current -> {
                    customer.setId(current.getId());
                    return customer;
                })
                .flatMap(repository::save)
                .doOnSuccess(c -> log.info("Cliente actualizado id={}", c.getId()));
    }

    @Override
    public Completable delete(String id) {
        return findById(id)
                .flatMapCompletable(repository::delete)
                .doOnComplete(() -> log.info("Cliente eliminado id={}", id));
    }
}