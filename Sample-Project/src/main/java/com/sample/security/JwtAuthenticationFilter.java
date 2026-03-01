package com.sample.security;

import io.jsonwebtoken.*;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import io.jsonwebtoken.security.SignatureException;
import com.sample.exceptions.JwtAuthenticationException;

import java.io.IOException;

@Slf4j
@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

	private final JwtService jwtService;
	private final CustomUserDetailsService userDetailsService;
	private final AuthenticationEntryPoint authenticationEntryPoint;

	@Override
	protected boolean shouldNotFilter(HttpServletRequest request) {
	    String path = request.getServletPath();
	    return path.startsWith("/api/auth/");
	}
	
	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
			throws ServletException, IOException {

		try {
			String authHeader = request.getHeader("Authorization");
			if (authHeader == null || !authHeader.startsWith("Bearer ")) {
				authenticationEntryPoint.commence(request, response,
						new JwtAuthenticationException("NOT_FOUND", "JWT token not found"));
			}

			String token = authHeader.substring(7);
			String username = jwtService.extractUsername(token);
			if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {

				UserDetails userDetails = userDetailsService.loadUserByUsername(username);
				if (!jwtService.isTokenValid(token, userDetails)) {
					throw new JwtAuthenticationException("INVALID_TOKEN", "JWT token is invalid");
				}
				var authToken = new org.springframework.security.authentication.UsernamePasswordAuthenticationToken(
						userDetails, null, userDetails.getAuthorities());
				SecurityContextHolder.getContext().setAuthentication(authToken);
			}
			filterChain.doFilter(request, response);
		} catch (ExpiredJwtException ex) {
			log.warn("JWT expired: {}", ex.getMessage());
			authenticationEntryPoint.commence(request, response,
					new JwtAuthenticationException("TOKEN_EXPIRED", "JWT token has expired"));
		} catch (SignatureException | MalformedJwtException ex) {
			log.warn("Malformed JWT: {}", ex.getMessage());
			authenticationEntryPoint.commence(request, response,
					new JwtAuthenticationException("TOKEN_MALFORMED", "JWT token is malformed"));
		} catch (UnsupportedJwtException ex) {
			log.warn("Unsupported JWT: {}", ex.getMessage());
			authenticationEntryPoint.commence(request, response,
					new JwtAuthenticationException("TOKEN_UNSUPPORTED", "JWT token is unsupported"));
		} catch (SecurityException | IllegalArgumentException ex) {
			log.warn("JWT signature invalid: {}", ex.getMessage());
			authenticationEntryPoint.commence(request, response,
					new JwtAuthenticationException("TOKEN_INVALID_SIGNATURE", "JWT signature validation failed"));
		} catch (JwtAuthenticationException ex) {
			authenticationEntryPoint.commence(request, response, ex);
		} catch (Exception ex) {
			log.error("Unexpected security error", ex);
			authenticationEntryPoint.commence(request, response,
					new JwtAuthenticationException("AUTHENTICATION_ERROR", "Authentication failed"));
		}
	}
}