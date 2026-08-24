package com.smartinfra.service.impl;

import com.smartinfra.model.Complaint;
import com.smartinfra.model.InfrastructureAsset;
import com.smartinfra.model.User;
import com.smartinfra.dto.ComplaintDTO;
import com.smartinfra.exception.AppException;
import com.smartinfra.repository.ComplaintRepository;
import com.smartinfra.repository.InfrastructureAssetRepository;
import com.smartinfra.service.ComplaintService;
import com.smartinfra.util.AuditUtil;
import com.smartinfra.util.PriorityUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ComplaintServiceImpl implements ComplaintService {

    private final ComplaintRepository complaintRepository;
    private final InfrastructureAssetRepository assetRepository;
    private final AuditUtil auditUtil;

    @Value("${app.uploads.dir:./uploads}")
    private String uploadsDir;

    @Override
    public List<ComplaintDTO.Response> list(User user, String status) {
        List<Complaint> complaints;

        boolean isCitizen = "citizen".equals(user.getRole());

        if (isCitizen && status != null && !status.isBlank()) {
            complaints = complaintRepository.findByCitizenIdAndStatusOrderByCreatedAtDesc(user.getId(), status);
        } else if (isCitizen) {
            complaints = complaintRepository.findByCitizenIdOrderByCreatedAtDesc(user.getId());
        } else if (status != null && !status.isBlank()) {
            complaints = complaintRepository.findByStatusOrderByCreatedAtDesc(status);
        } else {
            complaints = complaintRepository.findAllByOrderByCreatedAtDesc();
        }

        return complaints.stream()
                .map(c -> toResponse(c, true))
                .collect(Collectors.toList());
    }

    @Override
    public ComplaintDTO.Response getById(String id, User user) {
        Complaint complaint = complaintRepository.findById(id)
                .orElseThrow(() -> AppException.notFound("Complaint not found"));

        // Citizens can only view their own complaints
        if ("citizen".equals(user.getRole()) && !complaint.getCitizenId().equals(user.getId())) {
            throw AppException.forbidden("Forbidden");
        }

        return toResponse(complaint, true);
    }

    @Override
    public ComplaintDTO.Response create(ComplaintDTO.CreateRequest request,
                                         MultipartFile[] photos,
                                         MultipartFile voiceNote,
                                         User user) {
        InfrastructureAsset asset = assetRepository.findById(request.getAssetId())
                .orElseThrow(() -> AppException.notFound("Asset not found"));

        // Handle file uploads (replicates multer behavior)
        List<String> photoUrls = savePhotos(photos);
        String voiceNoteUrl = saveVoiceNote(voiceNote);

        Complaint complaint = new Complaint();
        complaint.setComplaintId(generateComplaintId());
        complaint.setAssetId(asset.getId());
        complaint.setCitizenId(user.getId());
        complaint.setCitizenName(user.getFullName());
        complaint.setDescription(request.getDescription().trim());
        complaint.setStatus("Pending");
        complaint.setPhotos(photoUrls);
        complaint.setVoiceNoteUrl(voiceNoteUrl);

        complaint = complaintRepository.save(complaint);

        // Increment complaintCount and recompute priority (replicates complaintController.js)
        asset.setComplaintCount(asset.getComplaintCount() + 1);
        int score = PriorityUtil.computeScore(asset.getCondition(), asset.getComplaintCount());
        asset.setPriorityScore(score);
        asset.setPriorityLevel(PriorityUtil.computeLevel(score));
        assetRepository.save(asset);

        auditUtil.logAction("Complaint raised", user.getEmail(), user.getId(),
                Map.of("complaintId", complaint.getComplaintId()));

        return toResponse(complaint, false);
    }

    @Override
    public ComplaintDTO.Response updateStatus(String id, ComplaintDTO.UpdateStatusRequest request, User user) {
        Complaint complaint = complaintRepository.findById(id)
                .orElseThrow(() -> AppException.notFound("Complaint not found"));

        String previous = complaint.getStatus();
        complaint.setStatus(request.getStatus());
        complaint = complaintRepository.save(complaint);

        auditUtil.logAction(
            "Complaint status changed: " + previous + " \u2192 " + request.getStatus(),
            user.getEmail(), user.getId(),
            Map.of("complaintId", complaint.getComplaintId())
        );

        return toResponse(complaint, false);
    }

    @Override
    public ComplaintDTO.Response submitFeedback(String id, ComplaintDTO.FeedbackRequest request, User user) {
        Complaint complaint = complaintRepository.findById(id)
                .orElseThrow(() -> AppException.notFound("Complaint not found"));

        if (!complaint.getCitizenId().equals(user.getId())) {
            throw AppException.forbidden("Forbidden");
        }
        if (!"Resolved".equals(complaint.getStatus())) {
            throw AppException.badRequest("Can only give feedback on resolved complaints");
        }
        if (complaint.getFeedback() != null && complaint.getFeedback().getSubmittedAt() != null) {
            throw AppException.badRequest("Feedback already submitted");
        }

        Complaint.Feedback feedback = new Complaint.Feedback();
        feedback.setRating(request.getRating());
        feedback.setComment(request.getComment() != null ? request.getComment() : "");
        feedback.setSubmittedAt(Instant.now());

        complaint.setFeedback(feedback);
        complaint = complaintRepository.save(complaint);

        auditUtil.logAction("Feedback submitted", user.getEmail(), user.getId(),
                Map.of("complaintId", complaint.getComplaintId()));

        return toResponse(complaint, false);
    }

    // ── Private helpers ──────────────────────────────────────────────────────

    /**
     * Replicates: 'CMP-' + randomBytes(4).toString('hex').toUpperCase()
     */
    private String generateComplaintId() {
        byte[] bytes = new byte[4];
        new Random().nextBytes(bytes);
        return "CMP-" + HexFormat.of().formatHex(bytes).toUpperCase();
    }

    private List<String> savePhotos(MultipartFile[] photos) {
        List<String> urls = new ArrayList<>();
        if (photos == null) return urls;
        int count = 0;
        for (MultipartFile photo : photos) {
            if (count >= 5 || photo == null || photo.isEmpty()) continue;
            try {
                String filename = saveFile(photo);
                urls.add("/uploads/complaints/" + filename);
                count++;
            } catch (IOException e) {
                // Skip failed uploads (matches multer's resilience)
            }
        }
        return urls;
    }

    private String saveVoiceNote(MultipartFile voiceNote) {
        if (voiceNote == null || voiceNote.isEmpty()) return null;
        try {
            String filename = saveFile(voiceNote);
            return "/uploads/complaints/" + filename;
        } catch (IOException e) {
            return null;
        }
    }

    private String saveFile(MultipartFile file) throws IOException {
        File complaintsDir = new File(uploadsDir, "complaints");
        complaintsDir.mkdirs();

        String originalName = file.getOriginalFilename() != null ? file.getOriginalFilename() : "";
        String ext = "";
        int dotIdx = originalName.lastIndexOf('.');
        if (dotIdx >= 0) {
            ext = originalName.substring(dotIdx);
        } else if (file.getContentType() != null && file.getContentType().startsWith("audio/")) {
            ext = ".webm";
        } else {
            ext = ".jpg";
        }

        byte[] randBytes = new byte[5];
        new Random().nextBytes(randBytes);
        String filename = System.currentTimeMillis() + "-" + HexFormat.of().formatHex(randBytes) + ext;
        File dest = new File(complaintsDir, filename);
        file.transferTo(dest);
        return filename;
    }

    private ComplaintDTO.Response toResponse(Complaint c, boolean populateAsset) {
        ComplaintDTO.Response r = new ComplaintDTO.Response();
        r.setId(c.getId());
        r.setComplaintId(c.getComplaintId());
        r.setCitizenId(c.getCitizenId());
        r.setCitizenName(c.getCitizenName());
        r.setDescription(c.getDescription());
        r.setStatus(c.getStatus());
        r.setPhotos(c.getPhotos());
        r.setVoiceNoteUrl(c.getVoiceNoteUrl());
        r.setCreatedAt(c.getCreatedAt());
        r.setUpdatedAt(c.getUpdatedAt());

        if (c.getFeedback() != null) {
            ComplaintDTO.FeedbackResponse fb = new ComplaintDTO.FeedbackResponse();
            fb.setRating(c.getFeedback().getRating());
            fb.setComment(c.getFeedback().getComment());
            fb.setSubmittedAt(c.getFeedback().getSubmittedAt());
            r.setFeedback(fb);
        }

        if (populateAsset) {
            // Populate assetId like Mongoose .populate('assetId', 'assetId type location zone condition status')
            assetRepository.findById(c.getAssetId()).ifPresentOrElse(
                asset -> {
                    ComplaintDTO.AssetRef ref = new ComplaintDTO.AssetRef();
                    ref.setId(asset.getId());
                    ref.setAssetId(asset.getAssetId());
                    ref.setType(asset.getType());
                    ref.setLocation(asset.getLocation());
                    ref.setZone(asset.getZone());
                    ref.setCondition(asset.getCondition());
                    ref.setStatus(asset.getStatus());
                    r.setAssetId(ref);
                },
                () -> r.setAssetId(c.getAssetId())
            );
        } else {
            r.setAssetId(c.getAssetId());
        }

        return r;
    }
}
