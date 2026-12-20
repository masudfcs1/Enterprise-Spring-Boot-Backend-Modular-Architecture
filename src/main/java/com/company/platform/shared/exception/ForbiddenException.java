package com.company.platform.shared.exception;

import org.springframework.http.HttpStatus;

public class ForbiddenException extends BaseDomainException {
    public ForbiddenException(String errorCode, String message) {
        super(errorCode, message, HttpStatus.FORBIDDEN);
    }

    public ForbiddenException(String message) {
        super("FORBIDDEN", message, HttpStatus.FORBIDDEN);
    }
}
