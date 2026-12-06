package dev.sorokin.eventmanager.user;

import dev.sorokin.eventmanager.security.jwt.AuthenticationService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/users")
public class UserController {
    private static final Logger log = LoggerFactory.getLogger(UserController.class);
    private final UserService userService;
    private final UserDtoConverter userDtoConverter;
    private final AuthenticationService authenticationService;

    public UserController(UserService userService, UserDtoConverter userDtoConverter, AuthenticationService authenticationService) {
        this.userService = userService;
        this.userDtoConverter = userDtoConverter;
        this.authenticationService = authenticationService;
    }

    @PostMapping
    public ResponseEntity<UserDto> registerUser(
            @Valid @RequestBody UserRegistrationDto userRegistration
    ) {
        log.info("Post request for sign up: login={}", userRegistration.login());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(userDtoConverter.toDto(userService.registerUser(userRegistration)));
    }

    @PostMapping("/auth")
    public ResponseEntity<JwtResponseDto> authenticateUser(
            @Valid @RequestBody UserCredentialsDto userCredentials
    ) {
        log.info("Post request for sign in: login={}", userCredentials.login());
        var token = authenticationService.authenticateUser(userCredentials);
        return ResponseEntity.status(HttpStatus.OK)
                .body(new JwtResponseDto(token));
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserDto> findUser(
            @PathVariable Long id
    ) {
        log.info("Get request to get user by id={}", id);
        return ResponseEntity.status(HttpStatus.OK)
                .body(userDtoConverter.toDto(userService.getUserById(id)));
    }
}
