package com.voyra.common;

import org.springframework.http.HttpStatus;

public enum ErrorCode {

    SUCCESS(0, "success", HttpStatus.OK),
    VALIDATION_ERROR(40000, "validation error", HttpStatus.BAD_REQUEST),
    RESOURCE_NOT_FOUND(40400, "resource not found", HttpStatus.NOT_FOUND),
    SYSTEM_ERROR(50000, "system error", HttpStatus.INTERNAL_SERVER_ERROR);

    private final int code;
    private final String message;
    private final HttpStatus httpStatus;

    ErrorCode(int code, String message, HttpStatus httpStatus) {
        this.code = code;
        this.message = message;
        this.httpStatus = httpStatus;
    }

    public int getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }

    public HttpStatus getHttpStatus() {
        return httpStatus;
    }
}
