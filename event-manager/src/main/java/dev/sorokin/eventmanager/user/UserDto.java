package dev.sorokin.eventmanager.user;

public record UserDto(
        Long id,
        String login,
        Integer age,
        UserRole role
) {
}
