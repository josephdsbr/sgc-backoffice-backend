package com.neat.sgcbackofficebackend.dto;

import java.time.LocalDate;
import java.util.UUID;

public record EmergencyLookupResponse(
        boolean found,
        String source,
        UUID beneficiaryId,
        String name,
        LocalDate birthDate,
        String cpf,
        String cardNumberMasked,
        String planName,
        String homePhone,
        String mobilePhone
) {}
