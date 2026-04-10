package kz.sdu.cityhealth.booking.service;

import kz.sdu.cityhealth.booking.dto.AvailableSlotDTO;
import kz.sdu.cityhealth.booking.entity.Appointment;
import kz.sdu.cityhealth.booking.entity.Schedule;
import kz.sdu.cityhealth.booking.exception.ResourceNotFoundException;
import kz.sdu.cityhealth.booking.repository.AppointmentRepository;
import kz.sdu.cityhealth.booking.repository.ScheduleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.time.*;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ScheduleService {

    private final ScheduleRepository scheduleRepository;
    private final AppointmentRepository appointmentRepository;

    public List<Schedule> getProviderSchedule(Long providerId) {
        return scheduleRepository.findByProviderId(providerId);
    }

    public List<AvailableSlotDTO> getAvailableSlots(Long providerId, LocalDate date) {
        DayOfWeek dayOfWeek = date.getDayOfWeek();

        Schedule schedule = scheduleRepository.findByProviderIdAndDayOfWeek(providerId, dayOfWeek)
                .orElseThrow(() -> new ResourceNotFoundException(
                    "Provider does not work on " + dayOfWeek));

        List<Appointment> existingAppointments = appointmentRepository.findByProviderIdAndDate(providerId, date);

        List<AvailableSlotDTO> slots = new ArrayList<>();
        LocalTime currentSlot = schedule.getStartTime();
        int slotDuration = 30; // 30 minutes per slot

        while (currentSlot.plusMinutes(slotDuration).isBefore(schedule.getEndTime()) ||
               currentSlot.plusMinutes(slotDuration).equals(schedule.getEndTime())) {

            LocalTime slotEnd = currentSlot.plusMinutes(slotDuration);

            boolean isDuringBreak = false;
            if (schedule.getBreakStart() != null && schedule.getBreakEnd() != null) {
                isDuringBreak = !currentSlot.isBefore(schedule.getBreakStart()) &&
                               currentSlot.isBefore(schedule.getBreakEnd());
            }

            LocalDateTime slotStartDateTime = LocalDateTime.of(date, currentSlot);
            LocalDateTime slotEndDateTime = LocalDateTime.of(date, slotEnd);

            boolean isBooked = existingAppointments.stream().anyMatch(apt ->
                apt.getStartTime().isBefore(slotEndDateTime) &&
                apt.getEndTime().isAfter(slotStartDateTime)
            );

            boolean isPast = slotStartDateTime.isBefore(LocalDateTime.now());

            boolean isAvailable = !isDuringBreak && !isBooked && !isPast;

            slots.add(new AvailableSlotDTO(currentSlot, slotEnd, isAvailable));

            currentSlot = slotEnd;
        }

        return slots;
    }
}

