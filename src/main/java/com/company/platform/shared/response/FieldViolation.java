package com.company.platform.shared.response;

public record FieldViolation(String field, String message, Object rejectedValue) {
}
