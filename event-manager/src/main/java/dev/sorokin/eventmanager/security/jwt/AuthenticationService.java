package dev.sorokin.eventmanager.security.jwt;

import dev.sorokin.eventmanager.user.UserCredentialsDto;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;


@Service
public class AuthenticationService {
    private final AuthenticationManager authenticationManager;
    private final JwtTokensManager jwtTokensManager;

    public AuthenticationService(AuthenticationManager authenticationManager, JwtTokensManager jwtTokensManager) {
        this.authenticationManager = authenticationManager;
        this.jwtTokensManager = jwtTokensManager;
    }

    public String authenticateUser(UserCredentialsDto userCredentials) {
        var authentication = authenticationManager.authenticate(
                UsernamePasswordAuthenticationToken.unauthenticated(
                        userCredentials.login(),
                        userCredentials.password()
                )
        );
        return jwtTokensManager.createToken(authentication.getName());
    }
}
