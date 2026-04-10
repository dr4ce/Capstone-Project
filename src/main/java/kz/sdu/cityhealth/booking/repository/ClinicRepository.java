package kz.sdu.cityhealth.booking.repository;

import kz.sdu.cityhealth.booking.entity.Clinic;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface ClinicRepository extends JpaRepository<Clinic, Long> {

    List<Clinic> findByH3Index(String h3Index);

    @Query("SELECT c FROM Clinic c WHERE c.h3Index IN :h3Indexes AND c.status = 'ACTIVE'")
    List<Clinic> findNearbyClinics(@Param("h3Indexes") List<String> h3Indexes);
}