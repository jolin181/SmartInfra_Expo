package com.smartinfra.model;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;



import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.List;

/**
 * Maps to 'complaints' collection.
 * assetId and citizenId are stored as String ObjectId references (not DBRefs),
 * matching Mongoose's behavior of storing ObjectIds as strings in BSON.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "complaints")
public class Complaint {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @Column(unique = true)
    private String complaintId; // e.g. CMP-A1B2C3D4

    private String assetId;   // ObjectId reference to InfrastructureAsset

    private String citizenId; // ObjectId reference to User

    private String citizenName;

    private String description;

    /** Enum: Pending | In Progress | Resolved */
    private String status = "Pending";

    @ElementCollection
    private List<String> photos;

    private String voiceNoteUrl;

    @Embedded
    private Feedback feedback;

    
    private Instant createdAt;

    
    private Instant updatedAt;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Embeddable
    public static class Feedback {
        private Integer rating;
        private String comment;
        private Instant submittedAt;
    }
    @PrePersist
    protected void onCreate() {
        createdAt = java.time.Instant.now();
        updatedAt = createdAt;
    }
    @PreUpdate
    protected void onUpdate() {
        updatedAt = java.time.Instant.now();
    }
}
