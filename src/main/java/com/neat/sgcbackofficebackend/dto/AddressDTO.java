package com.neat.sgcbackofficebackend.dto;

import java.util.UUID;

public record AddressDTO(
        UUID id,
        String postalCode,
        String street,
        String number,
        String neighborhood,
        String city,
        String country
) {}
