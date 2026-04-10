package kz.sdu.cityhealth.booking.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

public record RescheduleRequest(
        @NotNull(message = "New start time is required")
        @Future(message = "Start time must be in the future")
        LocalDateTime newStartTime,

        @NotNull(message = "New end time is required")
        @Future(message = "End time must be in the future")
        LocalDateTime newEndTime
) {}

