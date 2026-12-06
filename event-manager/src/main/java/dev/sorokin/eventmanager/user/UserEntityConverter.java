package dev.sorokin.eventmanager.user;

import org.springframework.stereotype.Component;

@Component
public class UserEntityConverter {
    public UserEntity toEntity(UserDomain user) {
        return new UserEntity(
                user.id(),
                user.login(),
                user.age(),
                user.passwordHash(),
                user.role()
        );
    }

    public UserDomain toDomain(UserEntity user) {
        return new UserDomain(
                user.getId(),
                user.getLogin(),
                user.getAge(),
                user.getPasswordHash(),
                user.getRole()
        );
    }
}
