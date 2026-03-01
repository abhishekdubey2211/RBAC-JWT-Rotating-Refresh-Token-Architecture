package com.sample.exceptions;

import org.springframework.http.HttpStatus;

public class CustomException extends BaseException {
    private static final long serialVersionUID = 1L;

    // Main constructor
    public CustomException(HttpStatus status, String errorCode, String message) {
        super(status, errorCode, message);
    }

    // Constructor without error code
    public CustomException(HttpStatus status, String message) {
        super(status, null, message);
    }

    // Constructor with cause
    public CustomException(HttpStatus status, String errorCode, String message, Throwable cause) {
        super(status, errorCode, message);
        initCause(cause);
    }

    // Factory methods for common status codes

    public static CustomException badRequest(String message) {
        return new CustomException(HttpStatus.BAD_REQUEST, "BAD_REQUEST", message);
    }

    public static CustomException badRequest(String errorCode, String message) {
        return new CustomException(HttpStatus.BAD_REQUEST, errorCode, message);
    }

    public static CustomException notFound(String message) {
        return new CustomException(HttpStatus.NOT_FOUND, "NOT_FOUND", message);
    }

    public static CustomException notFound(String errorCode, String message) {
        return new CustomException(HttpStatus.NOT_FOUND, errorCode, message);
    }

    public static CustomException conflict(String message) {
        return new CustomException(HttpStatus.CONFLICT, "CONFLICT", message);
    }

    public static CustomException conflict(String errorCode, String message) {
        return new CustomException(HttpStatus.CONFLICT, errorCode, message);
    }

    public static CustomException unauthorized(String message) {
        return new CustomException(HttpStatus.UNAUTHORIZED, "UNAUTHORIZED", message);
    }

    public static CustomException forbidden(String message) {
        return new CustomException(HttpStatus.FORBIDDEN, "FORBIDDEN", message);
    }

    public static CustomException internalServerError(String message) {
        return new CustomException(HttpStatus.INTERNAL_SERVER_ERROR, "INTERNAL_SERVER_ERROR", message);
    }
}