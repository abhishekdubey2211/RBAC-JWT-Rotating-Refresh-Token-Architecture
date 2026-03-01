//package com.jodo.user.exceptions;
//
//import jakarta.servlet.http.HttpServletRequest;
//import jakarta.validation.ConstraintViolation;
//import jakarta.validation.ConstraintViolationException;
//import org.springframework.dao.DataIntegrityViolationException;
//import org.springframework.http.HttpStatus;
//import org.springframework.http.ResponseEntity;
//import org.springframework.http.converter.HttpMessageNotReadableException;
//import org.springframework.web.HttpMediaTypeNotSupportedException;
//import org.springframework.web.HttpRequestMethodNotSupportedException;
//import org.springframework.web.bind.MethodArgumentNotValidException;
//import org.springframework.web.bind.MissingServletRequestParameterException;
//import org.springframework.web.bind.annotation.ControllerAdvice;
//import org.springframework.web.bind.annotation.ExceptionHandler;
//import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
//import org.springframework.web.reactive.resource.NoResourceFoundException;
//import org.springframework.web.server.MethodNotAllowedException;
//import org.springframework.web.servlet.NoHandlerFoundException;
//
//import com.jodo.user.model.dto.StandardResponse;
//
//import java.nio.file.AccessDeniedException;
//import java.util.List;
//import java.util.Map;
//import java.util.stream.Collectors;
//
//import javax.naming.AuthenticationException;
//
//@ControllerAdvice
//public class GlobalExceptionHandler2 {
//
//	// ==========================================================
//	// VALIDATION EXCEPTIONS
//	// ==========================================================
//
//	@ExceptionHandler(MethodArgumentNotValidException.class)
//	public ResponseEntity<StandardResponse<ErrorDetail>> handleMethodArgumentNotValid(
//			MethodArgumentNotValidException ex, HttpServletRequest request) {
//
//		Map<String, String> fieldErrors = ex.getBindingResult().getFieldErrors().stream()
//				.collect(Collectors.toMap(f -> f.getField(), f -> f.getDefaultMessage(), (a, b) -> a));
//
//		return buildError("VALIDATION_ERROR", "One or more fields are invalid", Map.of("fields", fieldErrors), request,
//				HttpStatus.BAD_REQUEST);
//	}
//
//	@ExceptionHandler(ConstraintViolationException.class)
//	public ResponseEntity<StandardResponse<ErrorDetail>> handleConstraintViolation(ConstraintViolationException ex,
//			HttpServletRequest request) {
//
//		String message = ex.getConstraintViolations().stream().map(ConstraintViolation::getMessage)
//				.collect(Collectors.joining(", "));
//		return buildError("VALIDATION_ERROR", message, null, request, HttpStatus.BAD_REQUEST);
//	}
//
//	@ExceptionHandler(HttpMessageNotReadableException.class)
//	public ResponseEntity<StandardResponse<ErrorDetail>> handleBadRequest(Exception ex, HttpServletRequest request) {
//		return buildError("BAD_REQUEST", ex.getMessage(), null, request, HttpStatus.BAD_REQUEST);
//	}
//
//	@ExceptionHandler(ResourceNotFoundException.class)
//	public ResponseEntity<StandardResponse<ErrorDetail>> handleResourceNotFound(ResourceNotFoundException ex,
//			HttpServletRequest request) {
//		return buildError(ex.getErrorCode(), ex.getMessage(), null, request, ex.getStatus());
//	}
//
//	@ExceptionHandler({ CustomException.class, ValidationException.class })
//	public ResponseEntity<StandardResponse<ErrorDetail>> handleCustomException(CustomException ex,
//			HttpServletRequest request) {
//		return buildError(ex.getErrorCode(), ex.getMessage(), null, request,
//				ex.getStatus() != null ? ex.getStatus() : HttpStatus.BAD_REQUEST);
//	}
//
//	// ==========================================================
//	// MISSING REQUEST PARAMETER (400)
//	// ==========================================================
//
//	@ExceptionHandler(MissingServletRequestParameterException.class)
//	public ResponseEntity<StandardResponse<ErrorDetail>> handleMissingRequestParam(
//			MissingServletRequestParameterException ex, HttpServletRequest request) {
//		String message = "Required request parameter '" + ex.getParameterName() + "' is missing";
//		return buildError("MISSING_REQUEST_PARAMETER", message, null, request, HttpStatus.BAD_REQUEST);
//	}
//
//	@ExceptionHandler(MethodArgumentTypeMismatchException.class)
//	public ResponseEntity<StandardResponse<ErrorDetail>> handleTypeMismatch(MethodArgumentTypeMismatchException ex,
//			HttpServletRequest request) {
//		String message = String.format("Invalid value '%s' for parameter '%s'", ex.getValue(), ex.getName());
//		return buildError("INVALID_PARAMETER", message, null, request, HttpStatus.BAD_REQUEST);
//	}
//
//	// ==========================================================
//	// ILLEGAL ARGUMENT
//	// ==========================================================
//
//	@ExceptionHandler(IllegalArgumentException.class)
//	public ResponseEntity<StandardResponse<ErrorDetail>> handleIllegalArgument(IllegalArgumentException ex,
//			HttpServletRequest request) {
//
//		return buildError("INVALID_ARGUMENT", ex.getMessage(), null, request, HttpStatus.BAD_REQUEST);
//	}
//	// ==========================================================
//	// DATABASE & BUSINESS LOGIC
//	// ==========================================================
//
//	@ExceptionHandler(DataIntegrityViolationException.class)
//	public ResponseEntity<StandardResponse<ErrorDetail>> handleDataIntegrityViolation(
//			DataIntegrityViolationException ex, HttpServletRequest request) {
//
//		return buildError("DATA_INTEGRITY_VIOLATION", "Invalid or duplicate data", null, request, HttpStatus.CONFLICT);
//	}
//
//	// ==========================================================
//	// AUTHORIZATION & SECURITY
//	// ==========================================================
//
//	@ExceptionHandler(AccessDeniedException.class)
//	public ResponseEntity<StandardResponse<ErrorDetail>> handleAccessDenied(AccessDeniedException ex,
//			HttpServletRequest request) {
//
//		return buildError("FORBIDDEN", "Access denied", null, request, HttpStatus.FORBIDDEN);
//	}
//
//	// ==========================================================
//	// UNAUTHORIZED (401)
//	// ==========================================================
//	@ExceptionHandler({ AuthenticationException.class, UnauthorizedException.class, JwtException.class })
//	public ResponseEntity<StandardResponse<ErrorDetail>> handleUnauthorized(AuthenticationException ex,
//			HttpServletRequest request) {
//
//		return buildError("UNAUTHORIZED", "Authentication required or token is invalid", null, request,
//				HttpStatus.UNAUTHORIZED);
//	}
//
//	// ==========================================================
//	// ROUTING ERRORS
//	// ==========================================================
//
//	@ExceptionHandler({ NoHandlerFoundException.class, NoResourceFoundException.class })
//	public ResponseEntity<StandardResponse<ErrorDetail>> handleNoRouteFound(Exception ex, HttpServletRequest request) {
//		return buildError("ROUTE_NOT_FOUND", "Requested endpoint does not exist", null, request, HttpStatus.NOT_FOUND);
//	}
//
//	@ExceptionHandler({ HttpRequestMethodNotSupportedException.class, MethodNotAllowedException.class })
//	public ResponseEntity<StandardResponse<ErrorDetail>> handleMethodNotSupported(HttpServletRequest request) {
//		return buildError("METHOD_NOT_ALLOWED", "HTTP method not allowed for this endpoint", null, request,
//				HttpStatus.METHOD_NOT_ALLOWED);
//	}
//
//	// ==========================================================
//	// HANDLE CUSTOM BASE EXCEPTION
//	// ==========================================================
//
//	@ExceptionHandler(BaseException.class)
//	public ResponseEntity<StandardResponse<ErrorDetail>> handleBaseException(BaseException ex,
//			HttpServletRequest request) {
//
//		return buildError(ex.getErrorCode(), ex.getMessage(), null, request, ex.getStatus());
//	}
//
//	// ==========================================================
//	// UNSUPPORTED MEDIA TYPE (415)
//	// ==========================================================
//
//	@ExceptionHandler(HttpMediaTypeNotSupportedException.class)
//	public ResponseEntity<StandardResponse<ErrorDetail>> handleMediaTypeNotSupported(
//			HttpMediaTypeNotSupportedException ex, HttpServletRequest request) {
//
//		return buildError("UNSUPPORTED_MEDIA_TYPE",
//				"Unsupported media type. Supported types: " + ex.getSupportedMediaTypes(), null, request,
//				HttpStatus.UNSUPPORTED_MEDIA_TYPE);
//	}
//
//	// ==========================================================
//	// FALLBACK (MUST BE LAST)
//	// ==========================================================
//
//	@ExceptionHandler(NullPointerException.class)
//	public ResponseEntity<StandardResponse<ErrorDetail>> handleNullPointer(NullPointerException ex,
//			HttpServletRequest request) {
//		return buildError("INTERNAL_ERROR", "Unexpected server error occurred", null, request,
//				HttpStatus.INTERNAL_SERVER_ERROR);
//	}
//
//	@ExceptionHandler(Exception.class)
//	public ResponseEntity<StandardResponse<ErrorDetail>> handleGlobalException(Exception ex,
//			HttpServletRequest request) {
//
//		return buildError("INTERNAL_SERVER_ERROR", "Unexpected server error", null, request,
//				HttpStatus.INTERNAL_SERVER_ERROR);
//	}
//
//	// ==========================================================
//	// COMMON BUILDER
//	// ==========================================================
//
//	private ResponseEntity<StandardResponse<ErrorDetail>> buildError(String code, String message,
//			Map<String, Object> details, HttpServletRequest request, HttpStatus status) {
//
//		ErrorDetail error = new ErrorDetail(code, message, details);
//		return new ResponseEntity<>(new StandardResponse<>(status.value(), "ERROR", error, request.getRequestURI()),
//				status);
//	}
//}
//package com;


