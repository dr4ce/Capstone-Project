package kz.sdu.cityhealth.booking.event;

public record AppointmentCreatedEvent(
        Long appointmentId,
        String patientEmail
) {
}
