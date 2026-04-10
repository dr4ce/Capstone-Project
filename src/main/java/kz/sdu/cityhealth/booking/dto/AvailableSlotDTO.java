package kz.sdu.cityhealth.booking.dto;

import java.time.LocalTime;

public record AvailableSlotDTO(
        LocalTime startTime,
        LocalTime endTime,
        Boolean isAvailable
) {}

