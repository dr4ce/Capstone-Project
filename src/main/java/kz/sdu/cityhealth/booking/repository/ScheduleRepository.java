package kz.sdu.cityhealth.booking.repository;

import kz.sdu.cityhealth.booking.entity.Schedule;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.DayOfWeek;
import java.util.List;
import java.util.Optional;

public interface ScheduleRepository extends JpaRepository<Schedule, Long> {
    List<Schedule> findByProviderId(Long providerId);
    Optional<Schedule> findByProviderIdAndDayOfWeek(Long providerId, DayOfWeek dayOfWeek);
}

