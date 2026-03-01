//package com.jodo.exceptions;
//
//import lombok.Getter;
//
//@Getter
//public enum ErrorCode {
//
//    // =======================
//    // Common Errors
//    // =======================
//    DATA_INTEGRITY_VIOLATION("DATA_INTEGRITY_VIOLATION", "Data integrity violation occurred"),
//    CONSTRAINT_VIOLATION("CONSTRAINT_VIOLATION", "Constraint violation occurred"),
//    DUPLICATE_ENTRY("DUPLICATE_ENTRY", "Duplicate entry found"),
//
//    
//    
//    NULL_POINTER("NULL_POINTER", "Unexpected null value encountered"),
//    NULL_POINTER_INITIALIZATION("NULL_POINTER_INITIALIZATION", "Required object not properly initialized"),
//    NULL_POINTER_DEPENDENCY("NULL_POINTER_DEPENDENCY", "Required dependency is null"),
//    NULL_POINTER_FIELD("NULL_POINTER_FIELD", "Required field is null"),
//    
//    // =======================
//    // Auth & Security
//    // =======================
//    AUTH_FAILED("AUTH_FAILED", "Authentication failed"),
//    UNAUTHORIZED("UNAUTHORIZED", "Unauthorized access"),
//    ACCESS_DENIED("ACCESS_DENIED", "Access denied"),
//    JWT_INVALID("JWT_INVALID", "Invalid JWT token"),
//    JWT_EXPIRED("JWT_EXPIRED", "JWT token has expired"),
//
//    // =======================
//    // Request Issues
//    // =======================
//    VALIDATION_ERROR("VALIDATION_ERROR", "One or more fields are invalid"),
//    METHOD_NOT_ALLOWED("METHOD_NOT_ALLOWED", "HTTP method not allowed"),
//    METHOD_NOT_SUPPORTED("METHOD_NOT_SUPPORTED", "HTTP method not supported for this endpoint : "),
//    ROUTE_NOT_FOUND("ROUTE_NOT_FOUND", "Requested route not found"),
//    BAD_REQUEST("BAD_REQUEST", "Invalid request"),
//    ILLEGAL_ARGUMENT("ILLEGAL_ARGUMENT", "Illegal argument provided"),
//    ROUTES_NOT_FOUND("ROUTES_NOT_FOUND","The requested route does not exist: "),
//    // =======================
//    // Server Issues
//    // =======================
//    INTERNAL_SERVER_ERROR("INTERNAL_SERVER_ERROR", "An unexpected server error occurred"),
//
//    // =======================
//    // Domain-specific
//    // =======================
//    USER_NOT_FOUND("USER_NOT_FOUND", "No user exists with the given ID"),
//    RESOURCE_NOT_FOUND("RESOURCE_NOT_FOUND", "Requested resource not found"),
//
//   MISSING_PARAMETER("MISSING_PARAMETER","Required request parameter is missing"),
//    MEDIA_TYPE_NOT_SUPPORTED("MEDIA_TYPE_NOT_SUPPORTED","Request media type is not supported" );
//
//    private final String code;
//    private final String description;
//
//    ErrorCode(String code, String description) {
//        this.code = code;
//        this.description = description;
//    }
//}
//package com;


