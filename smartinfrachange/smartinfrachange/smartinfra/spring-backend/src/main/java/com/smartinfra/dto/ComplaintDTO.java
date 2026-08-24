package com.smartinfra.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.*;
import lombok.Data;

import java.time.Instant;
import java.util.List;
public class ComplaintDTO {

    @Data
    public static class CreateRequest {
        @NotBlank(message = "assetId: Invalid value")
        private String assetId; // MongoDB ObjectId string

        @NotBlank(message = "description: Invalid value")
        private String description;
        // photos and voiceNote come as MultipartFile — not in this DTO
    }

    @Data
    public static class UpdateStatusRequest {
        @Pattern(regexp = "Pending|In Progress|Resolved",
                 message = "status must be one of: Pending, In Progress, Resolved")
        @NotBlank(message = "status is required")
        private String status;
    }

    @Data
    public static class FeedbackRequest {
        @Min(value = 1, message = "rating: Must be between 1 and 5")
        @Max(value = 5, message = "rating: Must be between 1 and 5")
        @NotNull(message = "rating: Required")
        private Integer rating;

        private String comment;
    }

    @Data
    public static class AssetRef {
        @JsonProperty("_id")
        private String id;
        private String assetId;
        private String type;
        private String location;
        private String zone;
        private String condition;
        private String status;
    }

    @Data
    public static class FeedbackResponse {
        private Integer rating;
        private String comment;
        private Instant submittedAt;
    }

    @Data
    public static class Response {
        @JsonProperty("_id")
        private String id;
        private String complaintId;
        private Object assetId; // AssetRef when populated, String when not
        private String citizenId;
        private String citizenName;
        private String description;
        private String status;
        private List<String> photos;
        private String voiceNoteUrl;
        private FeedbackResponse feedback;
        private Instant createdAt;
        private Instant updatedAt;
    }
}
