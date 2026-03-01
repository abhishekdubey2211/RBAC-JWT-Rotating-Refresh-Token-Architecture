package com.sample.model.entity;

import java.time.LocalDateTime;

import org.hibernate.annotations.UuidGenerator;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import com.fasterxml.jackson.annotation.JsonIdentityInfo;
import com.fasterxml.jackson.annotation.ObjectIdGenerators;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

@Entity
@Table(
    name = "password",
    uniqueConstraints = {
        @UniqueConstraint(name = "uk_password_user", columnNames = "user_id")
    }
)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@EntityListeners(AuditingEntityListener.class)
@JsonIdentityInfo(generator = ObjectIdGenerators.PropertyGenerator.class, property = "id")

public class Password {
	
    /* -------------------- Primary Key -------------------- */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(nullable = false, updatable = false)
    @EqualsAndHashCode.Include
    private Long id;
    
    /* -------------------- Relationship -------------------- */

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
        name = "user_id",
        nullable = false,
        unique = true,
        foreignKey = @ForeignKey(name = "fk_password_user")
    )
    private UserEntity user;

    /* -------------------- Password Data -------------------- */

    @NotBlank
    @Size(max = 255)
    @Column(nullable = false, length = 255)
    private String hashedPassword;

    @Size(max = 255)
    @Column(length = 255)
    private String salt;

    @Builder.Default
    @Column(nullable = false)
    private boolean mustChange = false;

    @Builder.Default
    @Column(nullable = false)
    private int failedAttempts = 0;

    @Builder.Default
    @Column(nullable = false)
    private boolean isExpired = false;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @LastModifiedDate
    @Column(name = "password_changed_at", nullable = false)
    private LocalDateTime passwordChangedAt;
}