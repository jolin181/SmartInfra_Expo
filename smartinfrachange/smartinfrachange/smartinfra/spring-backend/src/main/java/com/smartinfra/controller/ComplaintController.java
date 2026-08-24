package com.smartinfra.controller;

import com.smartinfra.model.User;
import com.smartinfra.dto.ComplaintDTO;
import com.smartinfra.service.ComplaintService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * Replicates routes/complaints.js:
 *   GET    /              -> list()         (any auth, citizen-scoped)
 *   GET    /:id           -> getById()      (any auth, citizen ownership)
 *   POST   /              -> create()       (any auth, multipart)
 *   PATCH  /:id/status    -> updateStatus() (official/superadmin)
 *   POST   /:id/feedback  -> submitFeedback() (citizen owner)
 */
@RestController
@RequestMapping("/api/complaints")
@RequiredArgsConstructor
public class ComplaintController {

    private final ComplaintService complaintService;

    @GetMapping
    public ResponseEntity<List<ComplaintDTO.Response>> list(
            @RequestParam(required = false) String status,
            @AuthenticationPrincipal User user) {
        return ResponseEntity.ok(complaintService.list(user, status));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ComplaintDTO.Response> getById(
            @PathVariable String id,
            @AuthenticationPrincipal User user) {
        return ResponseEntity.ok(complaintService.getById(id, user));
    }

    @PostMapping(consumes = {"multipart/form-data", "application/json"})
    public ResponseEntity<ComplaintDTO.Response> create(
            @RequestPart("assetId") String assetId,
            @RequestPart("description") String description,
            @RequestPart(value = "photos", required = false) MultipartFile[] photos,
            @RequestPart(value = "voiceNote", required = false) MultipartFile voiceNote,
            @AuthenticationPrincipal User user) {

        ComplaintDTO.CreateRequest request = new ComplaintDTO.CreateRequest();
        request.setAssetId(assetId);
        request.setDescription(description);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(complaintService.create(request, photos, voiceNote, user));
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('official','superadmin')")
    public ResponseEntity<ComplaintDTO.Response> updateStatus(
            @PathVariable String id,
            @Valid @RequestBody ComplaintDTO.UpdateStatusRequest request,
            @AuthenticationPrincipal User user) {
        return ResponseEntity.ok(complaintService.updateStatus(id, request, user));
    }

    @PostMapping("/{id}/feedback")
    public ResponseEntity<ComplaintDTO.Response> submitFeedback(
            @PathVariable String id,
            @Valid @RequestBody ComplaintDTO.FeedbackRequest request,
            @AuthenticationPrincipal User user) {
        return ResponseEntity.ok(complaintService.submitFeedback(id, request, user));
    }
}
