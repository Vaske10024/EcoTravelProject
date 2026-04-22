package com.ecotravel.maintenance.dto.response;

public record WorkerResponse(
        Long id,
        String firstName,
        String lastName,
        String speciality
) {
}
