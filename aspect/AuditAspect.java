package com.nutrimind.aspect;

import com.nutrimind.entity.AuditLog;
import com.nutrimind.repository.AuditLogRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.time.LocalDateTime;

@Aspect
@Component
public class AuditAspect {

    @Autowired
    private AuditLogRepository auditLogRepository;

    // Pointcut: Intercept all methods in the service package except GroqAIService and UserService
    @Pointcut("execution(* com.nutrimind.service.MealService.*(..)) || execution(* com.nutrimind.service.MoodService.*(..))")
    public void serviceMethods() {}

    @AfterReturning(pointcut = "serviceMethods()", returning = "result")
    public void logAfterServiceMethod(JoinPoint joinPoint, Object result) {
        try {
            String methodName = joinPoint.getSignature().getName();
            String entityType = joinPoint.getTarget().getClass().getSimpleName().replace("Service", "Log");
            
            // Try to extract ID if the result is an entity
            Long entityId = null;
            if (result != null) {
                try {
                    entityId = (Long) result.getClass().getMethod("getId").invoke(result);
                } catch (Exception e) {
                    // Ignore if no getId method
                }
            } else if (methodName.startsWith("delete")) {
                // For delete methods, the ID is usually the first argument
                Object[] args = joinPoint.getArgs();
                if (args.length > 0 && args[0] instanceof Long) {
                    entityId = (Long) args[0];
                }
            }

            // Get user info from session
            ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            String username = "SYSTEM";
            String ipAddress = "UNKNOWN";

            if (attributes != null) {
                HttpServletRequest request = attributes.getRequest();
                ipAddress = request.getRemoteAddr();
                HttpSession session = request.getSession(false);
                if (session != null && session.getAttribute("user") != null) {
                    username = (String) session.getAttribute("user");
                }
            }

            AuditLog auditLog = new AuditLog();
            auditLog.setUsername(username);
            auditLog.setAction(methodName.toUpperCase());
            auditLog.setEntityType(entityType);
            auditLog.setEntityId(entityId != null ? entityId : 0L);
            auditLog.setIpAddress(ipAddress);
            auditLog.setTimestamp(LocalDateTime.now());

            auditLogRepository.save(auditLog);
            
        } catch (Exception e) {
            System.err.println("Audit Logging failed: " + e.getMessage());
        }
    }
}
