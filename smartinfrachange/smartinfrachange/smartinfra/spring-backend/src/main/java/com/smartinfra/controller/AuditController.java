package com.smartinfra.controller;

import com.smartinfra.dto.AuditDTO;
import com.smartinfra.service.AuditService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Replicates routes/audit.js:
 *   GET / -> list() (official/superadmin)
 */
@RestController
@RequestMapping("/api/audit")
@RequiredArgsConstructor
public class AuditController {

    private final AuditService auditService;

    @GetMapping
    @PreAuthorize("hasAnyRole('official','superadmin')")
    public ResponseEntity<List<AuditDTO.Response>> list(
            @RequestParam(defaultValue = "50") int limit) {
        return ResponseEntity.ok(auditService.list(limit));
    }
}
