package com.sample.repository;


import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import com.sample.model.entity.UserSession;

import java.time.LocalDateTime;
import java.util.Optional;

public interface UserSessionRepository
        extends JpaRepository<UserSession, String> {

    Optional<UserSession> findByRefreshTokenHashAndRevokedFalse(String hash);
    
    @Modifying
    @Query("""
           UPDATE UserSession s
           SET s.revoked = true,
               s.logoutAt = :now,
               s.logoutReason = :reason
           WHERE s.userUniqueId = :userId
           AND s.revoked = false
           """)
    void revokeAllSessions(String userId,
                           LocalDateTime now,
                           String reason);

	Optional<UserSession> findByRefreshTokenHash(String hash);
}