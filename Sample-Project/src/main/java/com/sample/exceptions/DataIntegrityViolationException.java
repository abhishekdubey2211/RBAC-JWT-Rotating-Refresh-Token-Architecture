package com.sample.exceptions;

import org.springframework.http.HttpStatus;

public class DataIntegrityViolationException extends BaseException {
    public DataIntegrityViolationException(String message) {
        super(HttpStatus.CONFLICT, "DATA_INTEGRITY_VIOLATION", message);
    }
}