package com.smartinfra.controller;

import com.smartinfra.dto.AuthDTO;
import com.smartinfra.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * Replicates routes/admin.js:
 *   POST /officials -> createOfficial() (superadmin only)
 */
@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final AuthService authService;

    @PostMapping("/officials")
    @PreAuthorize("hasRole('superadmin')")
    public ResponseEntity<AuthDTO.CreateOfficialResponse> createOfficial(
            @Valid @RequestBody AuthDTO.CreateOfficialRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(authService.createOfficial(request));
    }
}
