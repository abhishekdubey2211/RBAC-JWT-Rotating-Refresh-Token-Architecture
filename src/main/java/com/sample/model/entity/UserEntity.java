package com.sample.model.entity;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import org.hibernate.annotations.UuidGenerator;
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
    name = "users",
    indexes = {
        @Index(name = "idx_user_email", columnList = "email_id"),
        @Index(name = "idx_user_unique_id", columnList = "user_unique_id"),
        @Index(name = "idx_user_username", columnList = "user_name"),
        @Index(name = "idx_user_contact_no", columnList = "contact_no")
    },
    uniqueConstraints = {
        @UniqueConstraint(name = "uk_user_email", columnNames = "email_id"),
        @UniqueConstraint(name = "uk_user_unique_id", columnNames = "user_unique_id"),
        @UniqueConstraint(name = "uk_user_username", columnNames = "user_name"),
        @UniqueConstraint(name = "uk_user_contact_no", columnNames = "contact_no")
    }
)
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@JsonIdentityInfo(generator = ObjectIdGenerators.PropertyGenerator.class, property = "id")

public class UserEntity {

    /* -------------------- Primary Key -------------------- */

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(nullable = false, updatable = false)
	@EqualsAndHashCode.Include
	private Long id;
	
    /* -------------------- Business Unique ID -------------------- */

    @Column(name = "user_unique_id", length = 50, nullable = false, updatable = false)
    private String userUniqueId;

    /* -------------------- Basic Info -------------------- */

    @NotBlank(message = "Username is required")
    @Size(min = 3, max = 30)
    @Pattern(regexp = "^[a-zA-Z0-9._-]+$")
    @Column(name = "user_name", nullable = false, length = 30)
    private String userName;

    @NotBlank
    @Size(min = 2, max = 50)
    @Column(name = "first_name", nullable = false, length = 50)
    private String firstName;

    @Size(max = 50)
    @Column(name = "middle_name", length = 50)
    private String middleName;

    @NotBlank
    @Size(min = 2, max = 50)
    @Column(name = "last_name", nullable = false, length = 50)
    private String lastName;

    /* -------------------- Contact Info -------------------- */

    @NotBlank
    @Email
    @Size(max = 100)
    @Column(name = "email_id", nullable = false, length = 100)
    private String emailId;

    @NotBlank
    @Pattern(regexp = "^[6-9][0-9]{9}$")
    @Column(name = "contact_no", nullable = false, length = 15)
    private String contactNo;

    /* -------------------- Profile -------------------- */

    @PastOrPresent
    @Column(name = "date_of_birth")
    private LocalDate dateOfBirth;

    @Size(max = 500)
    @Column(name = "profile_image", length = 500)
    private String profileImage;

    @Size(max = 500)
    @Column(length = 500)
    private String about;
    
    @OneToMany(
    	    mappedBy = "user",
    	    cascade = CascadeType.ALL,
    	    orphanRemoval = true,
    	    fetch = FetchType.LAZY
    	)
    private java.util.List<Address> addresses = new java.util.ArrayList<>();

    /* -------------------- Status -------------------- */

    @Builder.Default
    @Column(name = "is_active", nullable = false)
    private boolean enabled = true;
    
    @Builder.Default
    @Column(name = "account_non_Locked", nullable = false)
    private boolean accountNonLocked  = true;

    @Builder.Default
    @Column(name = "account_non_expired", nullable = false)
    private boolean accountNonExpired = true;

    /* -------------------- Security -------------------- */

    @OneToOne(mappedBy = "user", cascade = CascadeType.ALL,
              fetch = FetchType.LAZY, orphanRemoval = true, optional = false)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Password password;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
        name = "user_groups",
        joinColumns = @JoinColumn(
            name = "user_id",
            foreignKey = @ForeignKey(name = "fk_user_groups_user")
        ),
        inverseJoinColumns = @JoinColumn(
            name = "group_id",
            foreignKey = @ForeignKey(name = "fk_user_groups_group")
        )
    )
    private Set<Group> groups = new HashSet<>();
    
    /* -------------------- Auditing -------------------- */

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

    /* -------------------- Auto Business ID Generator -------------------- */
    @PrePersist
    public void generateBusinessId() {

        if (this.userUniqueId == null) {

            LocalDateTime now = LocalDateTime.now();

            // Format: yymmdd
            String datePart = now.format(DateTimeFormatter.ofPattern("yyMMdd"));

            // Format: hhmmsss (hour + minute + second + millis)
            String timePart = now.format(DateTimeFormatter.ofPattern("HHmmssSSS"));

            // 6 digit random number
            SecureRandom random = new SecureRandom();
            int randomNumber = 100000 + random.nextInt(900000);

            this.userUniqueId = String.format("USR-%s-%s-%06d",
                    datePart,
                    timePart,
                    randomNumber
            );
        }
    }
}