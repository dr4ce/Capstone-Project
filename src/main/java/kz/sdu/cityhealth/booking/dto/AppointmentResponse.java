package kz.sdu.cityhealth.booking.dto;

import java.time.LocalDateTime;

public record AppointmentResponse(
        Long id,
        Long providerId,
        String specialty,
        String patientName,
        String patientEmail,
        String providerName,
        String serviceName,
        String clinicName,
        LocalDateTime startTime,
        LocalDateTime endTime,
        String status,
        String notes
) {}

