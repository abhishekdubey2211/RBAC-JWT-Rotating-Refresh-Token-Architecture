package com.sample.controller;
import jakarta.servlet.http.*;
import lombok.RequiredArgsConstructor;

import java.io.IOException;
import java.time.Duration;
import java.util.Date;
import java.util.List;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.*;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import com.sample.exceptions.JwtAuthenticationException;
import com.sample.exceptions.RefreshTokenSecurityException;
import com.sample.model.dto.CaptchaResponse;
import com.sample.model.dto.LoginRequest;
import com.sample.model.dto.RefreshErrorCodes;
import com.sample.model.dto.TokenResponse;
import com.sample.model.dto.UserCreateRequestDTO;
import com.sample.model.dto.UserResponseDTO;
import com.sample.model.entity.UserSession;
import com.sample.security.CustomUserDetails;
import com.sample.security.JwtService;
import com.sample.service.UserService;
import com.sample.service.impl.CaptchaService;
import com.sample.service.impl.RefreshTokenService;

import io.jsonwebtoken.Claims;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

	private final AuthenticationManager authenticationManager;
	private final JwtService jwtService;
	private final RefreshTokenService refreshTokenService;
	private final UserService userService;

	@Value("${app.security.isProd}")
	private boolean isProd;

	@Value("${app.security.allowed-origins}")
	private List<String> allowedOrigins;
	
	@Value("${security.jwt.refresh-window}")
	private long refreshWindow;

	private final CaptchaService captchaService;

	@PostMapping("/captcha")
	public ResponseEntity<CaptchaResponse> captcha() throws IOException {
	    return ResponseEntity.ok(captchaService.generateCaptcha(false));
	}

	@PostMapping("/captcha/dotted")
	public ResponseEntity<CaptchaResponse> dottedCaptcha() throws IOException {
	    return ResponseEntity.ok(captchaService.generateCaptcha(true));
	}
	
	@PostMapping("/login")
	public ResponseEntity<?> login(@RequestBody LoginRequest request, HttpServletRequest httpRequest,
			HttpServletResponse httpResponse) {
		Authentication authentication = authenticationManager
				.authenticate(new UsernamePasswordAuthenticationToken(request.getLoginId(), request.getPassword()));
		CustomUserDetails user = (CustomUserDetails) authentication.getPrincipal();

		String rawRefresh = refreshTokenService.generateRawToken();
		String accessToken = jwtService.generateToken(user, refreshTokenService.hash(rawRefresh));

		refreshTokenService.createSession(user.getUserUniqueId(), user.getUsername(), rawRefresh,
				httpRequest.getRemoteAddr(), httpRequest.getHeader("User-Agent"));
		addRefreshCookie(httpResponse, rawRefresh);

		return ResponseEntity.ok(new TokenResponse(accessToken,jwtService.getTokenExpiry(accessToken)));
	}

	@PostMapping("/refresh")
	public ResponseEntity<?> refresh(HttpServletRequest request, HttpServletResponse response) {
		String rawRefresh = extractRefreshCookie(request);
		String authHeader = request.getHeader("Authorization");
		Claims claims = null;
		String accessToken = null;
		if (authHeader != null && authHeader.startsWith("Bearer ")) {
			accessToken = authHeader.substring(7);
			claims = jwtService.extractAllClaimsEvenIfExpired(accessToken);
			String nonce = claims.get("nonce", String.class);
			String uid = claims.get("uid", String.class);
			String expectedNonce = refreshTokenService.hash(rawRefresh);
			if (!expectedNonce.equals(nonce)) {
//				refreshTokenService.revokeAllUserSessions(uid, RefreshErrorCodes.SECURITY_POLICY_VIOLATION);
				throw new RefreshTokenSecurityException("TOKEN_BINDING_MISMATCH",
						"Access token and refresh token mismatch");
			}
		} else {
			throw new RefreshTokenSecurityException("ACCESS_TOKEN_NOT_FOUND", "Access token not found");
		}
		
	    // 🔒 Check refresh eligibility (5 min window)
	    Long eligible = isEligibleForRefresh(claims, refreshWindow);
	    if (eligible  <= refreshWindow) {
//			throw new RefreshTokenSecurityException("ACCESS_TOKEN_NOT_EXPIRED", "Access token not expired");
//	        // ❗ Not near expiry — return same token
	        addRefreshCookie(response, rawRefresh);
	        return ResponseEntity.ok(new TokenResponse(accessToken,eligible));
	    }


		// Validate refresh session (rotation + security checks)
		String newRefreshToken = refreshTokenService.validateAndRotate(rawRefresh, request.getRemoteAddr(),
				request.getHeader("User-Agent"));
		String newAccessToken = jwtService.generateTokenFromUserUniqueId(claims.get("sub", String.class),
				refreshTokenService.hash(newRefreshToken));
		addRefreshCookie(response, newRefreshToken);
		return ResponseEntity.ok(new TokenResponse(newAccessToken,jwtService.getTokenExpiry(newAccessToken)));
	}

	public Long isEligibleForRefresh(Claims claims, long refreshWindowMillis) {
		Date expiration = claims.getExpiration();
		if (expiration == null) {
			throw new JwtAuthenticationException("INVALID_TOKEN", "Token expiration missing");
		}
		long now = System.currentTimeMillis();
		long timeRemaining = expiration.getTime() - now;
		// Token already expired
//		if (timeRemaining <= 0) {
//			return true;
//		}
		// Token within refresh window (e.g., 5 minutes)
		return timeRemaining;
	}

	private void addRefreshCookie(HttpServletResponse response, String token) {

		ResponseCookie.ResponseCookieBuilder builder = ResponseCookie.from("refreshToken", token).httpOnly(true)
				.path("/").maxAge(Duration.ofDays(3));

		if (isProd) {
			builder.secure(true).sameSite("None");
		} else {
			builder.secure(false).sameSite("Lax");
		}

		response.addHeader("Set-Cookie", builder.build().toString());
	}

	private String extractRefreshCookie(HttpServletRequest request) {
		if (request.getCookies() == null)
			throw new RuntimeException("Refresh token missing");
		for (Cookie cookie : request.getCookies()) {
			if ("refreshToken".equals(cookie.getName()))
				return cookie.getValue();
		}
		throw new RuntimeException("Refresh token missing");
	}

	@PostMapping("/register")
	public ResponseEntity<UserResponseDTO> createUser(@RequestBody UserCreateRequestDTO userDTO) throws Exception {
		UserResponseDTO createdUser = userService.createUser(userDTO);
		return ResponseEntity.ok(createdUser);
	}

}