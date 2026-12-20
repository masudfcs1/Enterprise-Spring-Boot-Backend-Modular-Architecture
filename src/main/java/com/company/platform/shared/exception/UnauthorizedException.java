package com.company.platform.shared.exception;

import org.springframework.http.HttpStatus;

public class UnauthorizedException extends BaseDomainException {
    public UnauthorizedException(String errorCode, String message) {
        super(errorCode, message, HttpStatus.UNAUTHORIZED);
    }

    public UnauthorizedException(String message) {
        super("UNAUTHORIZED", message, HttpStatus.UNAUTHORIZED);
    }
}
