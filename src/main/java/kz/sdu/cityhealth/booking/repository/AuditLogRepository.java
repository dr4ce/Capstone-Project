package kz.sdu.cityhealth.booking.repository;

import kz.sdu.cityhealth.booking.entity.AuditLog;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {
}
