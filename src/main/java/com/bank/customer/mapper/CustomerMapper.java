package com.bank.customer.mapper;

import com.bank.customer.dto.CustomerRequest;
import com.bank.customer.dto.CustomerResponse;
import com.bank.customer.model.Customer;
import com.bank.customer.model.CustomerProfile;

public final class CustomerMapper {

    private CustomerMapper() { }

    public static Customer toEntity(CustomerRequest request) {
        return Customer.builder()
                .type(request.type())
                .profile(request.profile() != null ? request.profile() : CustomerProfile.STANDARD)
                .documentType(request.documentType())
                .documentNumber(request.documentNumber())
                .fullName(request.fullName())
                .email(request.email())
                .phone(request.phone())
                .build();
    }

    public static CustomerResponse toResponse(Customer customer) {
        return new CustomerResponse(
                customer.getId(),
                customer.getType(),
                customer.getProfile(),
                customer.getDocumentType(),
                customer.getDocumentNumber(),
                customer.getFullName(),
                customer.getEmail(),
                customer.getPhone());
    }
}