package com.sample.model.dto;

public final class RefreshErrorCodes {

	public static final String INVALID_REFRESH_TOKEN = "INVALID_REFRESH_TOKEN";
	public static final String TOKEN_REUSE_DETECTED = "TOKEN_REUSE_DETECTED";
	public static final String SESSION_EXPIRED = "SESSION_EXPIRED";
	public static final String ABSOLUTE_SESSION_EXPIRED = "ABSOLUTE_SESSION_EXPIRED";
	public static final String SECURITY_POLICY_VIOLATION = "SECURITY_POLICY_VIOLATION";

	private RefreshErrorCodes() {
	}
}