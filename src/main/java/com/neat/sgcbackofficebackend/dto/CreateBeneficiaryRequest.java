package com.neat.sgcbackofficebackend.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.util.UUID;

public record CreateBeneficiaryRequest(
        @NotNull UUID planId,
        @NotNull Boolean active,
        @NotBlank String cardNumber,
        @NotNull LocalDate cardValidityDate,
        @Valid @NotNull CreateAddressRequest address,
        String homePhone,
        @NotBlank String mobilePhone,
        String rg,
        @NotBlank String cpf,
        String email,
        @NotNull LocalDate birthDate,
        String responsibleName,
        String responsibleCpf,
        String responsibleRg
) {}
