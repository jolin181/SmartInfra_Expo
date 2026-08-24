package com.smartinfra.util;

import com.smartinfra.model.AuditLog;
import com.smartinfra.repository.AuditLogRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * Replicates server/utils/audit.js:
 *   export async function logAction(action, performedBy, userId, details = {}) {
 *     await AuditLog.create({ action, performedBy, userId, details });
 *   }
 *
 * Actions logged (from audit of all controllers):
 * - 'Asset created'         (assetId)
 * - 'Asset updated'         (assetId)
 * - 'Asset deleted'         (assetId)
 * - 'Complaint raised'      (complaintId)
 * - 'Complaint status changed: X -> Y' (complaintId)
 * - 'Feedback submitted'    (complaintId)
 * - 'Official account created' (email) — from admin route
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class AuditUtil {

    private final AuditLogRepository auditLogRepository;

    public void logAction(String action, String performedBy, String userId, Map<String, Object> details) {
        try {
            AuditLog log = new AuditLog();
            log.setAction(action);
            log.setPerformedBy(performedBy);
            log.setUserId(userId);
            log.setDetails(details != null ? details : Map.of());
            auditLogRepository.save(log);
        } catch (Exception e) {
            // Audit failures should not break the main operation (matches Node behavior)
            log.error("Failed to write audit log: {}", e.getMessage());
        }
    }
}
