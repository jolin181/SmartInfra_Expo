package com.smartinfra.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

import java.time.Instant;

public class AssetDTO {

    @Data
    public static class CreateRequest {
        @NotBlank(message = "assetId is required")
        private String assetId;

        @Pattern(regexp = "Road|Bridge|Streetlight|Water Supply|Hospital",
                 message = "type must be one of: Road, Bridge, Streetlight, Water Supply, Hospital")
        @NotBlank(message = "type is required")
        private String type;

        @NotBlank(message = "location is required")
        private String location;

        @NotBlank(message = "zone is required")
        private String zone;

        @DecimalMin(value = "-90.0", message = "latitude must be >= -90")
        @DecimalMax(value = "90.0", message = "latitude must be <= 90")
        private Double latitude;

        @DecimalMin(value = "-180.0", message = "longitude must be >= -180")
        @DecimalMax(value = "180.0", message = "longitude must be <= 180")
        private Double longitude;

        @Pattern(regexp = "Good|Moderate|Poor", message = "condition must be one of: Good, Moderate, Poor")
        @NotBlank(message = "condition is required")
        private String condition;

        private Instant lastMaintenanceDate;

        @Pattern(regexp = "Active|Under Maintenance|Closed",
                 message = "status must be one of: Active, Under Maintenance, Closed")
        @NotBlank(message = "status is required")
        private String status;
    }

    @Data
    public static class UpdateRequest {
        @DecimalMin(value = "-90.0", message = "latitude must be >= -90")
        @DecimalMax(value = "90.0", message = "latitude must be <= 90")
        private Double latitude;

        @DecimalMin(value = "-180.0", message = "longitude must be >= -180")
        @DecimalMax(value = "180.0", message = "longitude must be <= 180")
        private Double longitude;

        @Pattern(regexp = "Good|Moderate|Poor", message = "condition must be one of: Good, Moderate, Poor")
        private String condition;

        private Instant lastMaintenanceDate;

        @Pattern(regexp = "Active|Under Maintenance|Closed",
                 message = "status must be one of: Active, Under Maintenance, Closed")
        private String status;
    }

    @Data
    public static class Response {
        @JsonProperty("_id")
        private String id;
        private String assetId;
        private String type;
        private String location;
        private String zone;
        private Double latitude;
        private Double longitude;
        private String condition;
        private Instant lastMaintenanceDate;
        private String status;
        private int complaintCount;
        private String priorityLevel;
        private int priorityScore;
        private Instant createdAt;
        private Instant updatedAt;
    }
}
