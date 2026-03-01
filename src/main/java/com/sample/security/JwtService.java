package com.sample.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import com.sample.exceptions.JwtAuthenticationException;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class JwtService {

	@Value("${security.jwt.secret}")
	private String secret;

	@Value("${security.jwt.expiration}")
	private long expiration;

	private SecretKey key;
	private final CustomUserDetailsService customUserDetailsService;

	@PostConstruct
	public void init() {
		this.key = Keys.hmacShaKeyFor(secret.getBytes());
	}

	public String generateToken(CustomUserDetails userDetails, String nonce) {

		Map<String, String> claims = new HashMap<>();
		claims.put("uid", userDetails.getUserUniqueId());
		claims.put("nonce", nonce);
		return Jwts.builder().subject(userDetails.getUsername()).issuedAt(new Date()).claims(claims)
				.expiration(new Date(System.currentTimeMillis() + expiration)).signWith(key, Jwts.SIG.HS256).compact();
	}

	public Claims extractAllClaimsEvenIfExpired(String token) {
		if (token == null || token.isBlank()) {
			throw new JwtAuthenticationException("TOKEN_MISSING", "JWT token is missing");
		}
		try {
			return Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload();
		} catch (ExpiredJwtException ex) {
			// 🔥 Expired is allowed ONLY for refresh flow
			return ex.getClaims();
		} catch (io.jsonwebtoken.security.SignatureException ex) {
			throw new JwtAuthenticationException("INVALID_SIGNATURE", "JWT signature validation failed");
		} catch (MalformedJwtException ex) {
			throw new JwtAuthenticationException("MALFORMED_TOKEN", "JWT token is malformed");
		} catch (UnsupportedJwtException ex) {
			throw new JwtAuthenticationException("UNSUPPORTED_TOKEN", "JWT token type is unsupported");
		} catch (IllegalArgumentException ex) {
			throw new JwtAuthenticationException("INVALID_TOKEN", "JWT token is invalid");
		} catch (JwtException ex) {
			throw new JwtAuthenticationException("JWT_ERROR", "JWT validation failed");
		}
	}

	public String generateTokenFromUserUniqueId(String userUniqueId, String nonce) {
		CustomUserDetails userDetails = customUserDetailsService.loadUserByUsername(userUniqueId);
		return generateToken(userDetails, nonce);
	}

	public String extractUsername(String token) {
		return parseClaims(token).getSubject();
	}
	

    public Long getIssuedAtDate(String jwtToken) {
        return parseClaims(jwtToken).getIssuedAt().getTime();
    }

    public Long getTokenExpiry(String token) {
        return parseClaims(token).getExpiration().getTime();
    }


	public boolean isTokenValid(String token, UserDetails userDetails) {
		String username = extractUsername(token);
		return username.equals(userDetails.getUsername()) && !isTokenExpired(token);
	}

	private boolean isTokenExpired(String token) {
		return parseClaims(token).getExpiration().before(new Date());
	}

	private Claims parseClaims(String token) {
		return Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload();
	}
}