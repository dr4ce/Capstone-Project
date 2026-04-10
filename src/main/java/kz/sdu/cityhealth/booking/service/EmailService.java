package kz.sdu.cityhealth.booking.service;

import kz.sdu.cityhealth.booking.entity.Appointment;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import java.time.format.DateTimeFormatter;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailService {

    private final JavaMailSender mailSender;
    private static final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    @Async
    public void sendBookingConfirmation(String toEmail, Appointment appointment) {
        try {
            if (toEmail == null || appointment == null) {
                log.warn("Cannot send email: toEmail or appointment is null");
                return;
            }

            String patientName = appointment.getPatient() != null ? appointment.getPatient().getFullName() : "Patient";
            String providerName = getProviderName(appointment);
            String clinicName = appointment.getClinic() != null ? appointment.getClinic().getName() : "Clinic";
            String dateTime = appointment.getStartTime() != null ? appointment.getStartTime().format(formatter) : "TBD";

            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(toEmail);
            message.setSubject("Appointment Confirmation - CityHealth");
            message.setText(String.format(
                "Dear %s,\n\n" +
                "Your appointment has been confirmed!\n\n" +
                "Details:\n" +
                "Provider: %s\n" +
                "Date & Time: %s\n" +
                "Location: %s\n\n" +
                "Thank you for choosing CityHealth.\n\n" +
                "Best regards,\n" +
                "CityHealth Team",
                patientName,
                providerName,
                dateTime,
                clinicName
            ));

            mailSender.send(message);
            log.info("Booking confirmation email sent to: {}", toEmail);
        } catch (Exception e) {
            log.error("Failed to send booking confirmation email to: {}", toEmail, e);
        }
    }

    private String getProviderName(Appointment appointment) {
        if (appointment.getProvider() == null) {
            return "Doctor";
        }
        if (appointment.getProvider().getUser() == null) {
            return "Doctor (ID: " + appointment.getProvider().getId() + ")";
        }
        return appointment.getProvider().getUser().getFullName();
    }

    @Async
    public void sendCancellationNotice(String toEmail, Appointment appointment) {
        try {
            if (toEmail == null || appointment == null) {
                log.warn("Cannot send cancellation email: toEmail or appointment is null");
                return;
            }

            String patientName = appointment.getPatient() != null ? appointment.getPatient().getFullName() : "Patient";
            String providerName = getProviderName(appointment);
            String dateTime = appointment.getStartTime() != null ? appointment.getStartTime().format(formatter) : "TBD";

            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(toEmail);
            message.setSubject("Appointment Cancelled - CityHealth");
            message.setText(String.format(
                "Dear %s,\n\n" +
                "Your appointment has been cancelled.\n\n" +
                "Details:\n" +
                "Provider: %s\n" +
                "Date & Time: %s\n\n" +
                "If you have any questions, please contact us.\n\n" +
                "Best regards,\n" +
                "CityHealth Team",
                patientName,
                providerName,
                dateTime
            ));

            mailSender.send(message);
            log.info("Cancellation notice sent to: {}", toEmail);
        } catch (Exception e) {
            log.error("Failed to send cancellation notice to: {}", toEmail, e);
        }
    }

    @Async
    public void sendRescheduleNotice(String toEmail, Appointment appointment, String oldTime) {
        try {
            if (toEmail == null || appointment == null) {
                log.warn("Cannot send reschedule email: toEmail or appointment is null");
                return;
            }

            String patientName = appointment.getPatient() != null ? appointment.getPatient().getFullName() : "Patient";
            String providerName = getProviderName(appointment);
            String clinicName = appointment.getClinic() != null ? appointment.getClinic().getName() : "Clinic";
            String newTime = appointment.getStartTime() != null ? appointment.getStartTime().format(formatter) : "TBD";

            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(toEmail);
            message.setSubject("Appointment Rescheduled - CityHealth");
            message.setText(String.format(
                "Dear %s,\n\n" +
                "Your appointment has been rescheduled.\n\n" +
                "Old Time: %s\n" +
                "New Time: %s\n" +
                "Provider: %s\n" +
                "Location: %s\n\n" +
                "Best regards,\n" +
                "CityHealth Team",
                patientName,
                oldTime,
                newTime,
                providerName,
                clinicName
            ));

            mailSender.send(message);
            log.info("Reschedule notice sent to: {}", toEmail);
        } catch (Exception e) {
            log.error("Failed to send reschedule notice to: {}", toEmail, e);
        }
    }
}

