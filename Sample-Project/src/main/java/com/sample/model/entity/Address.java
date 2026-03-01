package com.sample.model.entity;

import java.time.LocalDateTime;

import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;
import com.fasterxml.jackson.annotation.JsonIdentityInfo;
import com.fasterxml.jackson.annotation.ObjectIdGenerators;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;

@Entity
@Table(
    name = "addresses",
    indexes = {
        @Index(name = "idx_address_user", columnList = "user_id"),
        @Index(name = "idx_address_zipcode", columnList = "zipcode")
    }
)
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@JsonIdentityInfo(generator = ObjectIdGenerators.PropertyGenerator.class, property = "id")

public class Address {

    /* -------------------- Primary Key -------------------- */

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(nullable = false, updatable = false)
    @EqualsAndHashCode.Include
    private Long id;

    /* -------------------- Relationship -------------------- */

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
        name = "user_id",
        nullable = false,
        foreignKey = @ForeignKey(name = "fk_address_user")
    )
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private UserEntity user;

    /* -------------------- Address Fields -------------------- */

    @Size(max = 50)
    @Column(name = "organisation_name", length = 20)
    private String organisationName; // HOME, WORK, BILLING etc.
    
    @NotBlank
    @Size(max = 20)
    @Column(name = "address_type", nullable = false, length = 20)
    private String addressType; // HOME, WORK, BILLING etc.

    @NotBlank
    @Size(max = 255)
    @Column(name = "address_line_1", nullable = false, length = 255)
    private String address1;

    @Size(max = 255)
    @Column(name = "address_line_2", length = 255)
    private String address2;

    @Size(max = 150)
    @Column(length = 150)
    private String landmark;

    @Size(max = 150)
    @Column(length = 150)
    private String village;

    @Size(max = 150)
    @Column(length = 150)
    private String taluka;

    @NotBlank
    @Size(max = 150)
    @Column(nullable = false, length = 150)
    private String district;

    @NotNull
    @Digits(integer = 6, fraction = 0)
    @Column(nullable = false)
    private Long zipcode;

    @NotBlank
    @Size(max = 150)
    @Column(nullable = false, length = 150)
    private String city;

    @NotBlank
    @Size(max = 150)
    @Column(nullable = false, length = 150)
    private String state;

    @NotBlank
    @Size(max = 150)
    @Column(nullable = false, length = 150)
    private String country;

    @Builder.Default
    @Column(name = "is_primary", nullable = false)
    private boolean isPrimary = false;

    @Column
    private Double longitude;

    @Column
    private Double latitude;

    /* -------------------- Auditing -------------------- */

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}