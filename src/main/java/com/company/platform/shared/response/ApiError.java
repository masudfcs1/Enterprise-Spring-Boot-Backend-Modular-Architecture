package com.company.platform.shared.response;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.List;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record ApiError(
        String code,
        String message,
        String path,
        List<FieldViolation> violations
) {
    public static ApiError of(String code, String message, String path) {
        return new ApiError(code, message, path, List.of());
    }
}
