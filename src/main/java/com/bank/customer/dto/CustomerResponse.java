package com.bank.customer.dto;

import com.bank.customer.model.CustomerProfile;
import com.bank.customer.model.CustomerType;
import com.bank.customer.model.DocumentType;

public record CustomerResponse(
        String id,
        CustomerType type,
        CustomerProfile profile,
        DocumentType documentType,
        String documentNumber,
        String fullName,
        String email,
        String phone) { }