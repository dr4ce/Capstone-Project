package kz.sdu.cityhealth.booking.repository;

import kz.sdu.cityhealth.booking.entity.Appointment;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface AppointmentRepository extends JpaRepository<Appointment, Long> {

    @EntityGraph(attributePaths = {"patient", "provider", "provider.user", "clinic", "service"})
    @Override
    Optional<Appointment> findById(Long id);

    @EntityGraph(attributePaths = {"patient", "provider", "provider.user", "clinic", "service"})
    @Override
    List<Appointment> findAll();

    @EntityGraph(attributePaths = {"patient", "provider", "provider.user", "clinic", "service"})
    List<Appointment> findByPatientId(Long patientId);

    @Query("SELECT a FROM Appointment a WHERE a.provider.id = :providerId " +
           "AND DATE(a.startTime) = :date")
    @EntityGraph(attributePaths = {"patient", "provider", "provider.user", "clinic", "service"})
    List<Appointment> findByProviderIdAndDate(@Param("providerId") Long providerId,
                                               @Param("date") LocalDate date);

    @Query("SELECT a FROM Appointment a WHERE a.provider.id = :providerId " +
           "AND a.status != 'CANCELLED' " +
           "AND ((a.startTime < :endTime AND a.endTime > :startTime))")
    List<Appointment> findConflicts(@Param("providerId") Long providerId,
                                     @Param("startTime") LocalDateTime startTime,
                                     @Param("endTime") LocalDateTime endTime);
}
