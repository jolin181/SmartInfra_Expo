package com.smartinfra.model;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import jakarta.persistence.*;

import java.time.Instant;

/**
 * Maps to 'infrastructureassets' collection (Mongoose auto-pluralizes InfrastructureAsset).
 *
 * Priority scoring (replicated from InfrastructureAsset.js):
 *   conditionWeight: Good=1, Moderate=2, Poor=3 (default 2)
 *   priorityScore = conditionWeight + (complaintCount * 2)
 *   priorityLevel: High if score>=6, Medium if score>=3, else Low
 *
 * priorityScore and priorityLevel are computed in PriorityUtil and set in the service layer
 * on every save/update (replicating the Mongoose pre('save') hook).
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "infrastructureassets")
public class InfrastructureAsset {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @Column(unique = true)
    private String assetId;

    /** Enum: Road | Bridge | Streetlight | Water Supply | Hospital */
    private String type;

    private String location;

    private String zone;

    private Double latitude;

    private Double longitude;

    /** Enum: Good | Moderate | Poor */
    private String condition;

    private Instant lastMaintenanceDate;

    /** Enum: Active | Under Maintenance | Closed */
    private String status;

    private int complaintCount = 0;

    /** Enum: High | Medium | Low */
    private String priorityLevel = "Low";

    private int priorityScore = 0;

    
    private Instant createdAt;

    
    private Instant updatedAt;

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
