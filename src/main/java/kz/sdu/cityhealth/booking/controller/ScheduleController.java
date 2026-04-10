package kz.sdu.cityhealth.booking.controller;

import kz.sdu.cityhealth.booking.dto.AvailableSlotDTO;
import kz.sdu.cityhealth.booking.entity.Schedule;
import kz.sdu.cityhealth.booking.service.ScheduleService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/schedules")
@RequiredArgsConstructor
public class ScheduleController {

    private final ScheduleService scheduleService;

    @GetMapping("/provider/{providerId}")
    public ResponseEntity<List<Schedule>> getProviderSchedule(@PathVariable Long providerId) {
        return ResponseEntity.ok(scheduleService.getProviderSchedule(providerId));
    }

    @GetMapping("/provider/{providerId}/available-slots")
    public ResponseEntity<List<AvailableSlotDTO>> getAvailableSlots(
            @PathVariable Long providerId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return ResponseEntity.ok(scheduleService.getAvailableSlots(providerId, date));
    }
}

