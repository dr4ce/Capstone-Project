package kz.sdu.cityhealth.booking.controller;

import jakarta.validation.Valid;
import kz.sdu.cityhealth.booking.dto.AppointmentRequest;
import kz.sdu.cityhealth.booking.dto.AppointmentResponse;
import kz.sdu.cityhealth.booking.dto.RescheduleRequest;
import kz.sdu.cityhealth.booking.entity.*;
import kz.sdu.cityhealth.booking.service.AppointmentService;
import kz.sdu.cityhealth.booking.service.UserService;
import kz.sdu.cityhealth.booking.service.ProviderService;
import kz.sdu.cityhealth.booking.service.ClinicService;
import kz.sdu.cityhealth.booking.service.ServiceService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/appointments")
@RequiredArgsConstructor
public class AppointmentController {
    private final AppointmentService appointmentService;
    private final UserService userService;
    private final ProviderService providerService;
    private final ClinicService clinicService;
    private final ServiceService serviceService;

    @PostMapping
    @PreAuthorize("hasAnyRole('PATIENT', 'BRANCH_ADMIN')")
    public ResponseEntity<Appointment> createAppointment(
            @Valid @RequestBody AppointmentRequest request) {
        Appointment app = new Appointment();

        // Load full entities from database
        User patient = userService.getUserById(request.patientId());
        Provider provider = providerService.getProviderById(request.providerId());
        Clinic clinic = clinicService.getClinicById(request.clinicId());

        app.setPatient(patient);
        app.setProvider(provider);
        app.setClinic(clinic);

        if (request.serviceId() != null) {
            Service service = serviceService.getServiceById(request.serviceId());
            app.setService(service);
        }

        app.setStartTime(request.startTime());
        app.setEndTime(request.endTime());
        app.setNotes(request.notes());

        Appointment created = appointmentService.createAppointment(app);
        return ResponseEntity.ok(created);
    }

    @GetMapping("/my")
    @PreAuthorize("hasRole('PATIENT')")
    public ResponseEntity<List<AppointmentResponse>> getMyAppointments(Authentication authentication) {
        String email = authentication.getName();
        User user = userService.getUserByEmail(email);
        return ResponseEntity.ok(appointmentService.getMyAppointments(user.getId()));
    }

    @PutMapping("/{id}/reschedule")
    @PreAuthorize("hasAnyRole('PATIENT', 'BRANCH_ADMIN')")
    public ResponseEntity<Appointment> rescheduleAppointment(
            @PathVariable Long id,
            @Valid @RequestBody RescheduleRequest request) {
        return ResponseEntity.ok(appointmentService.rescheduleAppointment(id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('PATIENT', 'BRANCH_ADMIN')")
    public ResponseEntity<Void> cancelAppointment(@PathVariable Long id) {
        appointmentService.cancelAppointment(id);
        return ResponseEntity.ok().build();
    }

    @GetMapping
    @PreAuthorize("hasRole('BRANCH_ADMIN')")
    public ResponseEntity<List<Appointment>> getAllAppointments(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(required = false) Long providerId) {
        return ResponseEntity.ok(appointmentService.getAllAppointmentsForAdmin(startDate, endDate, providerId));
    }

    @PutMapping("/{id}/status")
    @PreAuthorize("hasRole('BRANCH_ADMIN')")
    public ResponseEntity<Appointment> updateAppointmentStatus(
            @PathVariable Long id,
            @RequestParam AppointmentStatus status) {
        return ResponseEntity.ok(appointmentService.updateStatus(id, status));
    }
}
