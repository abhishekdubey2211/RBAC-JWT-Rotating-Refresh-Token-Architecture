package com.sample.exceptions;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.CredentialsExpiredException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.InternalAuthenticationServiceException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.authentication.AccountExpiredException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.server.MethodNotAllowedException;
import org.springframework.web.servlet.NoHandlerFoundException;
import org.springframework.web.servlet.resource.NoResourceFoundException;
import java.nio.file.AccessDeniedException;
import java.util.Map;
import java.util.stream.Collectors;
import com.sample.exceptions.UsernameNotFoundException;

@ControllerAdvice
public class GlobalExceptionHandler {

	// ==========================================================
	// UNAUTHORIZED (401)
	// ==========================================================
	
//	@ExceptionHandler({ AuthenticationException.class, UnauthorizedException.class })
//	public ResponseEntity<ErrorDetail> handleUnauthorized(AuthenticationException ex, HttpServletRequest request) {
//		return buildError("UNAUTHORIZED", "Authentication required or token is invalid", null, request,
//				HttpStatus.UNAUTHORIZED);
//	}

	@ExceptionHandler(JwtAuthenticationException.class)
	public ResponseEntity<ErrorDetail> handleJWTException(JwtAuthenticationException ex, HttpServletRequest request) {
		return buildError("UNAUTHORIZED", "Authentication required or token is invalid " + ex.getMessage(), null,request, HttpStatus.UNAUTHORIZED);
	}

	@ExceptionHandler(RefreshTokenSecurityException.class)
	public ResponseEntity<ErrorDetail> handleJWTException(RefreshTokenSecurityException ex, HttpServletRequest request) {
		return buildError("UNAUTHORIZED", ex.getMessage() , null,request, HttpStatus.UNAUTHORIZED);
	}
	
	@ExceptionHandler(BadCredentialsException.class)
	public ResponseEntity<ErrorDetail> handleBadCredentials(BadCredentialsException ex, HttpServletRequest request) {
		return buildError("UNAUTHORIZED", "Invalid password", null, request, HttpStatus.UNAUTHORIZED);
	}

	@ExceptionHandler(CredentialsExpiredException.class)
	public ResponseEntity<ErrorDetail> handleCredentialsExpired(CredentialsExpiredException ex,HttpServletRequest request) {
		return buildError("PASSWORD_EXPIRED", "Your password has expired. Please reset your password.", null, request,
				HttpStatus.UNAUTHORIZED);
	}

	@ExceptionHandler(AccountExpiredException.class)
	public ResponseEntity<ErrorDetail> handleAccountExpired(AccountExpiredException ex, HttpServletRequest request) {
		return buildError("ACCOUNT_EXPIRED", "Your account has expired.", null, request, HttpStatus.UNAUTHORIZED);
	}

	@ExceptionHandler(LockedException.class)
	public ResponseEntity<ErrorDetail> handleLocked(LockedException ex, HttpServletRequest request) {
		return buildError("ACCOUNT_LOCKED", "Your account is locked due to multiple failed attempts.", null, request,
				HttpStatus.UNAUTHORIZED);
	}

	@ExceptionHandler(DisabledException.class)
	public ResponseEntity<ErrorDetail> handleDisabled(DisabledException ex, HttpServletRequest request) {
		return buildError("ACCOUNT_DISABLED", "Your account is disabled. Please contact support.", null, request,
				HttpStatus.UNAUTHORIZED);
	}
	
	// ==========================================================
	// VALIDATION EXCEPTIONS
	// ==========================================================

	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<ErrorDetail> handleMethodArgumentNotValid(MethodArgumentNotValidException ex,
			HttpServletRequest request) {
		Map<String, String> fieldErrors = ex.getBindingResult().getFieldErrors().stream()
				.collect(Collectors.toMap(f -> f.getField(), f -> f.getDefaultMessage(), (a, b) -> a));
		return buildError("VALIDATION_ERROR", "One or more fields are invalid", Map.of("fields", fieldErrors), request,
				HttpStatus.BAD_REQUEST);
	}

	@ExceptionHandler(ConstraintViolationException.class)
	public ResponseEntity<ErrorDetail> handleConstraintViolation(ConstraintViolationException ex,
			HttpServletRequest request) {

		String message = ex.getConstraintViolations().stream().map(ConstraintViolation::getMessage)
				.collect(Collectors.joining(", "));
		return buildError("VALIDATION_ERROR", message, null, request, HttpStatus.BAD_REQUEST);
	}

	@ExceptionHandler(HttpMessageNotReadableException.class)
	public ResponseEntity<ErrorDetail> handleBadRequest(Exception ex, HttpServletRequest request) {
		return buildError("BAD_REQUEST", ex.getMessage(), null, request, HttpStatus.BAD_REQUEST);
	}

	@ExceptionHandler(ResourceNotFoundException.class)
	public ResponseEntity<ErrorDetail> handleResourceNotFound(ResourceNotFoundException ex,
			HttpServletRequest request) {
		return buildError(ex.getErrorCode(), ex.getMessage(), null, request, ex.getStatus());
	}

	@ExceptionHandler({ CustomException.class, ValidationException.class })
	public ResponseEntity<ErrorDetail> handleCustomException(CustomException ex, HttpServletRequest request) {
		return buildError(ex.getErrorCode(), ex.getMessage(), null, request,
				ex.getStatus() != null ? ex.getStatus() : HttpStatus.BAD_REQUEST);
	}

	@ExceptionHandler(UsernameNotFoundException.class)
	public ResponseEntity<ErrorDetail> handleUsernameNotFoundException(UsernameNotFoundException ex,
			HttpServletRequest request) {
		return buildError("INVALID_CREDENTIALS", ex.getMessage(), null, request, HttpStatus.UNAUTHORIZED);
	}
	
	@ExceptionHandler(InternalAuthenticationServiceException.class)
	public ResponseEntity<ErrorDetail> handleAuthFailure(RuntimeException ex, HttpServletRequest request) {
		return buildError("INVALID_CREDENTIALS", ex.getMessage(), null, request,HttpStatus.UNAUTHORIZED);
	}
	
	// ==========================================================
	// MISSING REQUEST PARAMETER (400)
	// ==========================================================

	@ExceptionHandler(MissingServletRequestParameterException.class)
	public ResponseEntity<ErrorDetail> handleMissingRequestParam(MissingServletRequestParameterException ex,
			HttpServletRequest request) {
		String message = "Required request parameter '" + ex.getParameterName() + "' is missing";
		return buildError("MISSING_REQUEST_PARAMETER", message, null, request, HttpStatus.BAD_REQUEST);
	}

	@ExceptionHandler(MethodArgumentTypeMismatchException.class)
	public ResponseEntity<ErrorDetail> handleTypeMismatch(MethodArgumentTypeMismatchException ex,
			HttpServletRequest request) {
		String message = String.format("Invalid value '%s' for parameter '%s'", ex.getValue(), ex.getName());
		return buildError("INVALID_PARAMETER", message, null, request, HttpStatus.BAD_REQUEST);
	}

	// ==========================================================
	// ILLEGAL ARGUMENT
	// ==========================================================

	@ExceptionHandler(IllegalArgumentException.class)
	public ResponseEntity<ErrorDetail> handleIllegalArgument(IllegalArgumentException ex, HttpServletRequest request) {

		return buildError("INVALID_ARGUMENT", ex.getMessage(), null, request, HttpStatus.BAD_REQUEST);
	}
	// ==========================================================
	// DATABASE & BUSINESS LOGIC
	// ==========================================================

	@ExceptionHandler(DataIntegrityViolationException.class)
	public ResponseEntity<ErrorDetail> handleDataIntegrityViolation(DataIntegrityViolationException ex,
			HttpServletRequest request) {

		return buildError("DATA_INTEGRITY_VIOLATION", "Invalid or duplicate data", null, request, HttpStatus.CONFLICT);
	}

	// ==========================================================
	// AUTHORIZATION & SECURITY
	// ==========================================================

	@ExceptionHandler(AccessDeniedException.class)
	public ResponseEntity<ErrorDetail> handleAccessDenied(AccessDeniedException ex, HttpServletRequest request) {

		return buildError("FORBIDDEN", "Access denied", null, request, HttpStatus.FORBIDDEN);
	}

	// ==========================================================
	// ROUTING ERRORS
	// ==========================================================

	@ExceptionHandler({ NoHandlerFoundException.class, NoResourceFoundException.class })
	public ResponseEntity<ErrorDetail> handleNoRouteFound(Exception ex, HttpServletRequest request) {
		return buildError("ROUTE_NOT_FOUND", "Requested endpoint does not exist", null, request, HttpStatus.NOT_FOUND);
	}

	@ExceptionHandler({ HttpRequestMethodNotSupportedException.class, MethodNotAllowedException.class })
	public ResponseEntity<ErrorDetail> handleMethodNotSupported(HttpServletRequest request) {
		return buildError("METHOD_NOT_ALLOWED", "HTTP method not allowed for this endpoint", null, request,
				HttpStatus.METHOD_NOT_ALLOWED);
	}

	// ==========================================================
	// HANDLE CUSTOM BASE EXCEPTION
	// ==========================================================

	@ExceptionHandler(BaseException.class)
	public ResponseEntity<ErrorDetail> handleBaseException(BaseException ex, HttpServletRequest request) {

		return buildError(ex.getErrorCode(), ex.getMessage(), null, request, ex.getStatus());
	}

	// ==========================================================
	// UNSUPPORTED MEDIA TYPE (415)
	// ==========================================================

	@ExceptionHandler(HttpMediaTypeNotSupportedException.class)
	public ResponseEntity<ErrorDetail> handleMediaTypeNotSupported(HttpMediaTypeNotSupportedException ex,
			HttpServletRequest request) {

		return buildError("UNSUPPORTED_MEDIA_TYPE",
				"Unsupported media type. Supported types: " + ex.getSupportedMediaTypes(), null, request,
				HttpStatus.UNSUPPORTED_MEDIA_TYPE);
	}

	// ==========================================================
	// FALLBACK (MUST BE LAST)
	// ==========================================================

	@ExceptionHandler(NullPointerException.class)
	public ResponseEntity<ErrorDetail> handleNullPointer(NullPointerException ex, HttpServletRequest request) {
		return buildError("INTERNAL_ERROR", "Unexpected server error occurred", null, request,
				HttpStatus.INTERNAL_SERVER_ERROR);
	}

	@ExceptionHandler(Exception.class)
	public ResponseEntity<ErrorDetail> handleGlobalException(Exception ex, HttpServletRequest request) {
		return buildError("INTERNAL_SERVER_ERROR", "Unexpected server error", null, request,
				HttpStatus.INTERNAL_SERVER_ERROR);
	}

	// ==========================================================
	// COMMON BUILDER
	// ==========================================================

	private ResponseEntity<ErrorDetail> buildError(String code, String message, Map<String, Object> details,
			HttpServletRequest request, HttpStatus status) {
		ErrorDetail error = new ErrorDetail(code, message, details);
		return new ResponseEntity<>(error, status);
	}
}
