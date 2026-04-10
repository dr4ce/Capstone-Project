package kz.sdu.cityhealth.booking.repository;

import kz.sdu.cityhealth.booking.entity.Provider;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ProviderRepository extends JpaRepository<Provider, Long> {
    List<Provider> findByClinicId(Long clinicId);
}
