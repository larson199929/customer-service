package com.bank.customer.dto;

import com.bank.customer.model.CustomerProfile;
import com.bank.customer.model.CustomerType;
import com.bank.customer.model.DocumentType;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CustomerRequest(
        @NotNull CustomerType type,
        CustomerProfile profile,
        @NotNull DocumentType documentType,
        @NotBlank String documentNumber,
        @NotBlank String fullName,
        @Email String email,
        String phone) { }