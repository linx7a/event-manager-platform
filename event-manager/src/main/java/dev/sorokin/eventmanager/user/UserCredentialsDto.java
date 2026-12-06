package dev.sorokin.eventmanager.user;

import jakarta.validation.constraints.NotBlank;

public record UserCredentialsDto(
        @NotBlank
        String login,
        @NotBlank
        String password
) {
}
