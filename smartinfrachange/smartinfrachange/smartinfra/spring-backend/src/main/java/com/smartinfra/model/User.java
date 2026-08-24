package com.smartinfra.model;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import jakarta.persistence.*;

import java.time.Instant;

/**
 * Maps to the 'users' collection (Mongoose auto-pluralizes 'User' -> 'users').
 * Role is immutable after creation — enforced in UserServiceImpl.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @Column(unique = true)
    private String email;

    private String password; // bcrypt-hashed, strength 10

    private String fullName;

    /** Enum values: superadmin | official | citizen */
    private String role;

    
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
