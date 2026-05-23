package com.neat.sgcbackofficebackend.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CreateCompanyRequest(
        @NotBlank @Pattern(regexp = "\\d{14}", message = "CNPJ deve conter 14 dígitos") String cnpj,
        @NotBlank @Size(max = 255) String legalName,
        @Size(max = 255) String tradeName,
        @Email @Size(max = 255) String email,
        @Size(max = 500) String website,
        @Size(max = 20) String primaryPhone,
        @Size(max = 20) String secondaryPhone,
        Boolean active,
        @Valid CreateAddressRequest address
) {}
