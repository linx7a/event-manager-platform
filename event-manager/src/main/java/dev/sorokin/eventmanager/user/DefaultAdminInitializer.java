package dev.sorokin.eventmanager.user;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DefaultAdminInitializer implements ApplicationRunner {
    private static final String DEFAULT_ADMIN = "admin";
    private static final Logger log = LoggerFactory.getLogger(DefaultAdminInitializer.class);
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public DefaultAdminInitializer(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(ApplicationArguments args) throws Exception {
        if (userRepository.existsByLogin(DEFAULT_ADMIN)) {
            return;
        }
        var hashedPassword = passwordEncoder.encode("admin");
        var admin = new UserEntity(
                null,
                DEFAULT_ADMIN,
                20,
                hashedPassword,
                UserRole.ADMIN
        );
        userRepository.save(admin);
        log.info("Default admin user created");
    }
}
