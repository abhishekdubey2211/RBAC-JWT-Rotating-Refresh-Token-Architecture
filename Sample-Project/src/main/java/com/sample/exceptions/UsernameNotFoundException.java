package com.sample.exceptions;

import org.springframework.http.HttpStatus;

public class UsernameNotFoundException extends BaseException {
	private static final long serialVersionUID = 8505824984187150279L;

	public UsernameNotFoundException(String resourceName, String fieldName, Object fieldValue) {
        super(HttpStatus.UNAUTHORIZED,"INVALID_CREDENTIALS",String.format("%s not found with %s: '%s'", resourceName, fieldName, fieldValue));
    }
}
