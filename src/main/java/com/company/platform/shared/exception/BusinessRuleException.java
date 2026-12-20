package com.company.platform.shared.exception;

import org.springframework.http.HttpStatus;

public class BusinessRuleException extends BaseDomainException {
    public BusinessRuleException(String errorCode, String message) {
        super(errorCode, message, HttpStatus.UNPROCESSABLE_ENTITY);
    }
}
