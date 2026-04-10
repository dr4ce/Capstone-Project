package kz.sdu.cityhealth.booking.service;

import kz.sdu.cityhealth.booking.aop.AuditAction;
import kz.sdu.cityhealth.booking.dto.AppointmentResponse;
import kz.sdu.cityhealth.booking.dto.RescheduleRequest;
import kz.sdu.cityhealth.booking.entity.Appointment;
import kz.sdu.cityhealth.booking.entity.AppointmentStatus;
import kz.sdu.cityhealth.booking.exception.AppointmentConflictException;
import kz.sdu.cityhealth.booking.exception.ResourceNotFoundException;
import kz.sdu.cityhealth.booking.repository.AppointmentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AppointmentService {
    private final AppointmentRepository appointmentRepository;
    private final EmailService emailService;
    private static final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    @Transactional
    @AuditAction(action = "CREATE", entityName = "Appointment")
    public Appointment createAppointment(Appointment appointment) {
        if (hasConflict(appointment.getProvider().getId(),
                       appointment.getStartTime(),
                       appointment.getEndTime())) {
            throw new AppointmentConflictException(
                "Time slot is not available. Please choose a different time.");
        }

        appointment.setStatus(AppointmentStatus.PENDING);
        Appointment savedAppointment = appointmentRepository.save(appointment);

        // Reload with all relationships to avoid lazy loading issues
        Appointment fullAppointment = appointmentRepository.findById(savedAppointment.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Appointment not found"));

        // Send confirmation email with fully loaded entity
        emailService.sendBookingConfirmation(
            fullAppointment.getPatient().getEmail(),
            fullAppointment
        );

        return fullAppointment;
    }

    public boolean hasConflict(Long providerId, LocalDateTime startTime, LocalDateTime endTime) {
        List<Appointment> conflicts = appointmentRepository.findConflicts(providerId, startTime, endTime);
        return !conflicts.isEmpty();
    }

    public Appointment getAppointmentById(Long id) {
        return appointmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment not found with id: " + id));
    }

    public List<AppointmentResponse> getMyAppointments(Long userId) {
        return appointmentRepository.findByPatientId(userId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public List<AppointmentResponse> getAllAppointments(LocalDate date, Long providerId) {
        if (date != null && providerId != null) {
            return appointmentRepository.findByProviderIdAndDate(providerId, date).stream()
                    .map(this::mapToResponse)
                    .collect(Collectors.toList());
        } else if (providerId != null) {
            // Get all appointments for provider (can be extended)
            return appointmentRepository.findAll().stream()
                    .filter(a -> a.getProvider().getId().equals(providerId))
                    .map(this::mapToResponse)
                    .collect(Collectors.toList());
        } else {
            return appointmentRepository.findAll().stream()
                    .map(this::mapToResponse)
                    .collect(Collectors.toList());
        }
    }

    public List<Appointment> getAllAppointmentsForAdmin(LocalDate startDate, LocalDate endDate, Long providerId) {
        return appointmentRepository.findAll().stream()
                .filter(a -> {
                    boolean matches = true;
                    if (providerId != null) {
                        matches = a.getProvider().getId().equals(providerId);
                    }
                    if (matches && startDate != null) {
                        matches = !a.getStartTime().toLocalDate().isBefore(startDate);
                    }
                    if (matches && endDate != null) {
                        matches = !a.getStartTime().toLocalDate().isAfter(endDate);
                    }
                    return matches;
                })
                .collect(Collectors.toList());
    }

    @Transactional
    @AuditAction(action = "RESCHEDULE", entityName = "Appointment")
    public Appointment rescheduleAppointment(Long id, RescheduleRequest request) {
        Appointment appointment = getAppointmentById(id);

        String oldTime = appointment.getStartTime().format(formatter);

        if (hasConflict(appointment.getProvider().getId(),
                       request.newStartTime(),
                       request.newEndTime())) {
            throw new AppointmentConflictException(
                "New time slot is not available. Please choose a different time.");
        }

        appointment.setStartTime(request.newStartTime());
        appointment.setEndTime(request.newEndTime());

        Appointment updated = appointmentRepository.save(appointment);

        emailService.sendRescheduleNotice(
            updated.getPatient().getEmail(),
            updated,
            oldTime
        );

        return updated;
    }

    @Transactional
    @AuditAction(action = "DELETE", entityName = "Appointment")
    public void cancelAppointment(Long id) {
        Appointment appointment = getAppointmentById(id);
        appointment.setStatus(AppointmentStatus.CANCELLED);
        appointmentRepository.save(appointment);

        emailService.sendCancellationNotice(
            appointment.getPatient().getEmail(),
            appointment
        );
    }

    @Transactional
    public Appointment updateStatus(Long id, AppointmentStatus status) {
        Appointment appointment = getAppointmentById(id);
        appointment.setStatus(status);
        return appointmentRepository.save(appointment);
    }

    private AppointmentResponse mapToResponse(Appointment appointment) {
        return new AppointmentResponse(
                appointment.getId(),
                appointment.getProvider().getId(),
                appointment.getProvider().getSpecialty(),
                appointment.getPatient().getFullName(),
                appointment.getPatient().getEmail(),
                appointment.getProvider().getUser().getFullName(),
                appointment.getService() != null ? appointment.getService().getName() : "N/A",
                appointment.getClinic().getName(),
                appointment.getStartTime(),
                appointment.getEndTime(),
                appointment.getStatus().name(),
                appointment.getNotes()
        );
    }
}
