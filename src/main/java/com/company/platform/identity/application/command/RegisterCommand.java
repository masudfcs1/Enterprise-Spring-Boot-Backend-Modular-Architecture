package com.company.platform.identity.application.command;

public record RegisterCommand(
        String email,
        String password,
        String firstName,
        String lastName
) {
}
