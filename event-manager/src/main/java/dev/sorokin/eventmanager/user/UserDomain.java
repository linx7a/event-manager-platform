package dev.sorokin.eventmanager.user;

public record UserDomain(
        Long id,
        String login,
        Integer age,
        String passwordHash,
        UserRole role
) {
}
