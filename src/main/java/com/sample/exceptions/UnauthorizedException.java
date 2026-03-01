package com.sample.exceptions;

import org.springframework.http.HttpStatus;

public class UnauthorizedException extends BaseException {
	private static final long serialVersionUID = -3874053479609933945L;

	public UnauthorizedException(String message) {
        super(HttpStatus.UNAUTHORIZED,"UNAUTHORIZED", message);

    }
}
