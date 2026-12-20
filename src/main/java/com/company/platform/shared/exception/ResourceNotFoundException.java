package com.company.platform.shared.exception;

import org.springframework.http.HttpStatus;

public class ResourceNotFoundException extends BaseDomainException {
    public ResourceNotFoundException(String resource, Object identifier) {
        super("RESOURCE_NOT_FOUND", resource + " not found for identifier: " + identifier, HttpStatus.NOT_FOUND);
    }

    public ResourceNotFoundException(String message) {
        super("RESOURCE_NOT_FOUND", message, HttpStatus.NOT_FOUND);
    }
}
