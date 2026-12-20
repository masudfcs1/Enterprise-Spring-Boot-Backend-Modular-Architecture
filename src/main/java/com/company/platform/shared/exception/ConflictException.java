package com.company.platform.shared.exception;

import org.springframework.http.HttpStatus;

public class ConflictException extends BaseDomainException {
    public ConflictException(String errorCode, String message) {
        super(errorCode, message, HttpStatus.CONFLICT);
    }

    public ConflictException(String message) {
        super("CONFLICT", message, HttpStatus.CONFLICT);
    }
}
