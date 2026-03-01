package com.sample.model.entity;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonIdentityInfo;
import com.fasterxml.jackson.annotation.ObjectIdGenerators;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;


import jakarta.persistence.*;
import java.util.UUID;

@Entity
@Table(name = "user_sessions")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserSession {

    @Id
    private String sessionId;

    @Column(nullable = false)
    private String userUniqueId;

    @Column(nullable = false)
    private String loginId;

    @Column(nullable = false, length = 512)
    private String refreshTokenHash;

    @Column(nullable = false)
    private String ipAddress;

    @Column(nullable = false, length = 1000)
    private String userAgent;

    @Column(nullable = false)
    private LocalDateTime issuedAt;

    @Column(nullable = false)
    private LocalDateTime lastRotatedAt;

    @Column(nullable = false)
    private LocalDateTime expiresAt; // sliding expiry

    @Column(nullable = false)
    private LocalDateTime absoluteExpiry;

    private LocalDateTime logoutAt;
    private String logoutReason;

    @Column(nullable = false)
    private boolean revoked;

    @PrePersist
    public void generateId() {
        if (sessionId == null) {
            sessionId = UUID.randomUUID().toString();
        }
    }

    public boolean isExpired() {
        return LocalDateTime.now().isAfter(expiresAt)
                || LocalDateTime.now().isAfter(absoluteExpiry);
    }
}