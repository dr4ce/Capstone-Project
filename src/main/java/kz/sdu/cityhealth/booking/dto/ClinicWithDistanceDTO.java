package kz.sdu.cityhealth.booking.dto;

import kz.sdu.cityhealth.booking.entity.Clinic;

public record ClinicWithDistanceDTO(
    Long id,
    String name,
    String address,
    String status,
    Double distanceKm
) {
    public static ClinicWithDistanceDTO fromClinic(Clinic clinic, double distanceKm) {
        return new ClinicWithDistanceDTO(
            clinic.getId(),
            clinic.getName(),
            clinic.getAddress(),
            clinic.getStatus(),
            Math.round(distanceKm * 100.0) / 100.0  // Round to 2 decimal places
        );
    }
}

