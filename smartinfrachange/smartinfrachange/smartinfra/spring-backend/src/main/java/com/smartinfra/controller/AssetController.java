package com.smartinfra.controller;

import com.smartinfra.model.User;
import com.smartinfra.dto.AssetDTO;
import com.smartinfra.service.AssetService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * Replicates routes/assets.js:
 *   GET    /           -> list()       (any auth)
 *   GET    /:assetId   -> getByAssetId() (any auth)
 *   POST   /           -> create()    (official/superadmin)
 *   PATCH  /:assetId   -> update()    (official/superadmin)
 *   DELETE /:assetId   -> delete()    (official/superadmin)
 */
@RestController
@RequestMapping("/api/assets")
@RequiredArgsConstructor
public class AssetController {

    private final AssetService assetService;

    @GetMapping
    public ResponseEntity<List<AssetDTO.Response>> list(
            @RequestParam(required = false) String zone,
            @RequestParam(required = false) String type) {
        return ResponseEntity.ok(assetService.list(zone, type));
    }

    @GetMapping("/{assetId}")
    public ResponseEntity<AssetDTO.Response> getById(@PathVariable String assetId) {
        return ResponseEntity.ok(assetService.getByAssetId(assetId));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('official','superadmin')")
    public ResponseEntity<AssetDTO.Response> create(
            @Valid @RequestBody AssetDTO.CreateRequest request,
            @AuthenticationPrincipal User user) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(assetService.create(request, user.getEmail(), user.getId()));
    }

    @PatchMapping("/{assetId}")
    @PreAuthorize("hasAnyRole('official','superadmin')")
    public ResponseEntity<AssetDTO.Response> update(
            @PathVariable String assetId,
            @Valid @RequestBody AssetDTO.UpdateRequest request,
            @AuthenticationPrincipal User user) {
        return ResponseEntity.ok(assetService.update(assetId, request, user.getEmail(), user.getId()));
    }

    @DeleteMapping("/{assetId}")
    @PreAuthorize("hasAnyRole('official','superadmin')")
    public ResponseEntity<Map<String, String>> delete(
            @PathVariable String assetId,
            @AuthenticationPrincipal User user) {
        assetService.delete(assetId, user.getEmail(), user.getId());
        return ResponseEntity.ok(Map.of("message", "Asset deleted"));
    }
}
