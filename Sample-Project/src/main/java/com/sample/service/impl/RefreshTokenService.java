package com.sample.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import com.sample.exceptions.RefreshTokenSecurityException;
import com.sample.model.dto.RefreshErrorCodes;
import com.sample.model.entity.UserSession;
import com.sample.repository.UserSessionRepository;

import jakarta.transaction.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Base64;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RefreshTokenService {

	private final UserSessionRepository sessionRepository;

	private static final Duration SLIDING_TTL = Duration.ofDays(3);
	private static final Duration ABSOLUTE_TTL = Duration.ofDays(30);

	public String generateRawToken() {
		return generateBusinessId() + "." + UUID.randomUUID();
	}

	public String generateBusinessId() {
		LocalDateTime now = LocalDateTime.now();
		String datePart = now.format(DateTimeFormatter.ofPattern("yyMMdd"));
		String timePart = now.format(DateTimeFormatter.ofPattern("HHmmssSSS"));
		SecureRandom random = new SecureRandom();
		int randomNumber = 100000 + random.nextInt(900000);
		return String.format("SESSION-%s-%s-%06d", datePart, timePart, randomNumber);
	}

	public String hash(String rawToken) {
		MessageDigest digest;
		try {
			digest = MessageDigest.getInstance("SHA-256");

			String saltedInput = rawToken;
			byte[] hashedBytes = digest.digest(saltedInput.getBytes(StandardCharsets.UTF_8));
			return Base64.getEncoder().encodeToString(hashedBytes);

		} catch (NoSuchAlgorithmException e) {
			e.printStackTrace();
		}
		return null;
	}

	public UserSession createSession(String userUniqueId, String loginId, String rawRefresh, String ip,
			String userAgent) {

		LocalDateTime now = LocalDateTime.now();

		UserSession session = UserSession.builder().userUniqueId(userUniqueId).loginId(loginId)
				.refreshTokenHash(hash(rawRefresh)).ipAddress(ip).userAgent(userAgent).issuedAt(now).lastRotatedAt(now)
				.expiresAt(now.plus(SLIDING_TTL)).absoluteExpiry(now.plus(ABSOLUTE_TTL)).revoked(false).build();

		return sessionRepository.save(session);
	}

//
//	@Transactional
//	public UserSession validateAndRotate(String rawRefresh) {
//
//		String hash = hash(rawRefresh);
//		LocalDateTime now = LocalDateTime.now();
//
//		Optional<UserSession> optionalSession = sessionRepository.findByRefreshTokenHash(hash);
//
//		// 🚨 Case 1 — Token not found at all
//		if (optionalSession.isEmpty()) {
//
//			// This is suspicious. Possible reuse or tampering.
//			// We cannot know which user directly.
//			throw new SecurityException("Invalid refresh token");
//		}
//
//		UserSession session = optionalSession.get();
//
//		// 🚨 Case 2 — Token already revoked
//		if (session.isRevoked()) {
//			revokeAllUserSessions(session.getUserUniqueId(), LogoutReason.TOKEN_REUSE_DETECTED);
//			throw new SecurityException("Refresh token reuse detected");
//		}
//
//		// 🚨 Case 3 — Absolute expiry reached
//		if (now.isAfter(session.getAbsoluteExpiry())) {
//			revokeAllUserSessions(session.getUserUniqueId(), LogoutReason.ABSOLUTE_EXPIRY);
//			throw new SecurityException("Session expired. Please login again.");
//		}
//
//		// 🚨 Case 4 — Sliding expiry reached
//		if (now.isAfter(session.getExpiresAt())) {
//			revokeAllUserSessions(session.getUserUniqueId(), LogoutReason.TOKEN_EXPIRED);
//			throw new SecurityException("Session expired. Please login again.");
//		}
//
//		if (Duration.between(session.getLastRotatedAt(), now).getSeconds() < 2) {
//			revokeAllUserSessions(session.getUserUniqueId(), LogoutReason.SECURITY_POLICY_VIOLATION);
//			throw new SecurityException("Session expired. Please login again.");
//		}
//		
//		if (!session.getIpAddress().equals(currentIp)) {
//		    revokeAllUserSessions(userId,
//		        LogoutReason.SECURITY_POLICY_VIOLATION);
//		}
//
//		if (!session.getUserAgent().equals(currentAgent)) {
//		    revokeAllUserSessions(userId,
//		        LogoutReason.SECURITY_POLICY_VIOLATION);
//		}
//		// ✅ VALID → ROTATE
//		String newRaw = generateRawToken();
//		String newHash = hash(newRaw);
//
//		session.setRefreshTokenHash(newHash);
//		session.setLastRotatedAt(now);
//		session.setExpiresAt(now.plus(SLIDING_TTL));
//
//		sessionRepository.save(session);
//
//		return session;
//	}
//
//	@Transactional
//	public void revokeAllUserSessions(String userId, LogoutReason reason) {
//
//		sessionRepository.revokeAllSessions(userId, LocalDateTime.now(), reason.name());
//	}
	@Transactional
	public String validateAndRotate(String rawRefresh, String currentIp, String currentAgent) {

		String hash = hash(rawRefresh);
		LocalDateTime now = LocalDateTime.now();

		Optional<UserSession> optionalSession = sessionRepository.findByRefreshTokenHash(hash);

		// 🚨 Case 1 — Token not found
		if (optionalSession.isEmpty()) {
			throw new RefreshTokenSecurityException(RefreshErrorCodes.INVALID_REFRESH_TOKEN, "Invalid refresh token");
		}

		UserSession session = optionalSession.get();

		String userId = session.getUserUniqueId();

		// 🚨 Case 2 — Already revoked → possible reuse attack
		if (session.isRevoked()) {

			revokeAllUserSessions(userId, RefreshErrorCodes.TOKEN_REUSE_DETECTED);

			throw new RefreshTokenSecurityException(RefreshErrorCodes.TOKEN_REUSE_DETECTED,
					"Suspicious refresh token reuse detected");
		}

		// 🚨 Case 3 — Absolute expiry
		if (now.isAfter(session.getAbsoluteExpiry())) {

			revokeAllUserSessions(userId, RefreshErrorCodes.ABSOLUTE_SESSION_EXPIRED);

			throw new RefreshTokenSecurityException(RefreshErrorCodes.ABSOLUTE_SESSION_EXPIRED,
					"Session expired. Please login again.");
		}

		// 🚨 Case 4 — Sliding expiry
		if (now.isAfter(session.getExpiresAt())) {

			revokeAllUserSessions(userId, RefreshErrorCodes.SESSION_EXPIRED);

			throw new RefreshTokenSecurityException(RefreshErrorCodes.SESSION_EXPIRED,
					"Session expired. Please login again.");
		}

		// 🚨 Case 5 — Rapid refresh abuse
		if (Duration.between(session.getLastRotatedAt(), now).getSeconds() < 2) {

			revokeAllUserSessions(userId, RefreshErrorCodes.SECURITY_POLICY_VIOLATION);

			throw new RefreshTokenSecurityException(RefreshErrorCodes.SECURITY_POLICY_VIOLATION,
					"Suspicious activity detected");
		}

		// 🚨 Case 6 — IP mismatch
		if (!session.getIpAddress().equals(currentIp)) {

			revokeAllUserSessions(userId, RefreshErrorCodes.SECURITY_POLICY_VIOLATION);

			throw new RefreshTokenSecurityException(RefreshErrorCodes.SECURITY_POLICY_VIOLATION,
					"Security policy violation detected");
		}

		// 🚨 Case 7 — User-Agent mismatch
		if (!session.getUserAgent().equals(currentAgent)) {

			revokeAllUserSessions(userId, RefreshErrorCodes.SECURITY_POLICY_VIOLATION);

			throw new RefreshTokenSecurityException(RefreshErrorCodes.SECURITY_POLICY_VIOLATION,
					"Security policy violation detected");
		}

		// ✅ VALID → ROTATE
		String newRaw = generateRawToken();
		String newHash = hash(newRaw);

		session.setRefreshTokenHash(newHash);
		session.setLastRotatedAt(now);
		session.setExpiresAt(now.plus(SLIDING_TTL));
		sessionRepository.save(session);

		return newRaw;
	}

	@Transactional
	public void revokeAllUserSessions(String userId, String securityPolicyViolation) {

		sessionRepository.revokeAllSessions(userId, LocalDateTime.now(), securityPolicyViolation);
	}

}