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
import java.util.Map;

/**
 * Maps to 'auditlogs' collection.
 * details is Map<String,Object> to match Mongoose's Mixed type (free-form).
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "auditlogs")
public class AuditLog {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    private String action;

    private String performedBy; // user email

    private String userId; // ObjectId reference to User (may be null for system actions)

    @JdbcTypeCode(SqlTypes.JSON)
    private Map<String, Object> details;

    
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
