package dev.sorokin.eventmanager.user;

import jakarta.persistence.EntityNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService {
    private static final Logger log = LoggerFactory.getLogger(UserService.class);
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserEntityConverter userEntityConverter;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder, UserEntityConverter userEntityConverter) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.userEntityConverter = userEntityConverter;
    }

    public UserDomain registerUser(UserRegistrationDto userRegistrationDto) {
        if (userRepository.existsByLogin(userRegistrationDto.login())) {
            throw new IllegalArgumentException("Username already taken");
        }
        var hashedPassword = passwordEncoder.encode(userRegistrationDto.password());
        var userToSave = new UserDomain(
                null,
                userRegistrationDto.login(),
                userRegistrationDto.age(),
                hashedPassword,
                UserRole.USER
        );
        var savedUser = userRepository.save(userEntityConverter.toEntity(userToSave));
        log.info("Saved user with id={}", savedUser.getId());
        return userEntityConverter.toDomain(savedUser);
    }

    public UserDomain getUserById(Long id) {
        var user = userRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("No found user by id=%s".formatted(id)));
        log.info("Found user with id=%s".formatted(id));
        return userEntityConverter.toDomain(user);
    }

    public UserDomain getCurrentUser() {
        var authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null) {
            throw new IllegalStateException("Authentication not found");
        }
        var login = authentication.getName();
        var user = userRepository.findByLogin(login)
                .orElseThrow(() -> new EntityNotFoundException("No found user by login=%s".formatted(login)));
        log.info("Current user={}", login);
        return userEntityConverter.toDomain(user);
    }
}
