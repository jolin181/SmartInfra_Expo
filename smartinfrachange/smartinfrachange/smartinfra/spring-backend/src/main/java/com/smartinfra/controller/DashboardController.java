package com.smartinfra.controller;

import com.smartinfra.dto.AnalyticsDTO;
import com.smartinfra.service.AnalyticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Replicates routes/dashboard.js:
 *   GET /stats -> dashboard() (any auth)
 *
 * The frontend api.ts calls /dashboard/stats (not /analytics/dashboard),
 * so both must exist and return the same data.
 */
@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final AnalyticsService analyticsService;

    @GetMapping("/stats")
    public ResponseEntity<AnalyticsDTO> stats() {
        return ResponseEntity.ok(analyticsService.dashboard());
    }
}
