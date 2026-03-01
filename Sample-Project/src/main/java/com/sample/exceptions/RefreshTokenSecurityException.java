package com.sample.exceptions;

import org.springframework.security.core.AuthenticationException;

public class RefreshTokenSecurityException extends AuthenticationException {

    private final String errorCode;

    public RefreshTokenSecurityException(String errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }

    public String getErrorCode() {
        return errorCode;
    }
}