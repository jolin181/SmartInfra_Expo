package com.smartinfra.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.time.Instant;
import java.util.Map;

public class AuditDTO {

    @Data
    public static class Response {
        @JsonProperty("_id")
        private String id;
        private String action;
        private String performedBy;
        private String userId;
        private Map<String, Object> details;
        private Instant createdAt;
        private Instant updatedAt;
    }
}
