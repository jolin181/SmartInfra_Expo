package com.smartinfra.controller;

import com.smartinfra.dto.AnalyticsDTO;
import com.smartinfra.service.AnalyticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * Replicates routes/analytics.js:
 *   GET /dashboard -> dashboard() (official/superadmin)
 */
@RestController
@RequestMapping("/api/analytics")
@RequiredArgsConstructor
public class AnalyticsController {

    private final AnalyticsService analyticsService;

    @GetMapping("/dashboard")
    @PreAuthorize("hasAnyRole('official','superadmin')")
    public ResponseEntity<AnalyticsDTO> dashboard() {
        return ResponseEntity.ok(analyticsService.dashboard());
    }
}
