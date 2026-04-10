package kz.sdu.cityhealth.booking.event;

import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class NotificationWorker {

    @Async
    @EventListener
    public void processAppointmentCreation(AppointmentCreatedEvent event) throws InterruptedException {
        log.info("[WORKER] Caught APPOINTMENT_CREATED event. Queuing email for: {}",
                event.patientEmail());

        Thread.sleep(2000);

        log.info("[WORKER] Success: Email sent for appointment ID: {}",
                event.appointmentId());
    }
}
