package dev.sorokin.eventmanager.user;

import org.springframework.stereotype.Component;

@Component
public class UserDtoConverter {
    public UserDto toDto(UserDomain user) {
        return new UserDto(
                user.id(),
                user.login(),
                user.age(),
                user.role()
        );
    }
}
