package com.ecotravel.accommodation.dto.response;

public record AddressResponse(
        Long id,
        String city,
        String zipCode,
        String streetAddress
) {
}
