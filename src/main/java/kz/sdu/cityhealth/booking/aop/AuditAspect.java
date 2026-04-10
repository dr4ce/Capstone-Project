package kz.sdu.cityhealth.booking.aop;

import kz.sdu.cityhealth.booking.entity.AuditLog;
import kz.sdu.cityhealth.booking.repository.AuditLogRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;
import java.lang.reflect.Method;

@Aspect
@Component
@RequiredArgsConstructor
@Slf4j
public class AuditAspect {

    private final AuditLogRepository auditLogRepository;

    @AfterReturning(pointcut = "@annotation(auditAnnotation)", returning = "result")
    public void logActivity(JoinPoint joinPoint, AuditAction auditAnnotation, Object result) {
        try {
            AuditLog auditLog = new AuditLog();
            auditLog.setUserId(999L);
            auditLog.setAction(auditAnnotation.action());
            auditLog.setEntityName(auditAnnotation.entityName());

            if (result != null) {
                Method getIdMethod = result.getClass().getMethod("getId");
                Long entityId = (Long) getIdMethod.invoke(result);
                auditLog.setEntityId(entityId);
            } else {
                auditLog.setEntityId(0L);
            }

            auditLogRepository.save(auditLog);
            log.info("[AUDIT] Audit record saved: {} on table {}",
                    auditAnnotation.action(),
                    auditAnnotation.entityName());

        } catch (Exception e) {
            log.error("[AUDIT] Error writing audit log: {}", e.getMessage());
        }
    }
}
