package dev.sorokin.eventmanager.security.jwt;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import javax.crypto.SecretKey;
import java.util.Date;

@Component
public class JwtTokensManager {
    private final SecretKey key;
    private final long expirationTime;

    public JwtTokensManager(
            @Value("${jwt.secret-key}") String key,
            @Value("${jwt.lifetime}") long expirationTime) {
        this.key = Keys.hmacShaKeyFor(Decoders.BASE64.decode(key));
        this.expirationTime = expirationTime;
    }

    public String createToken(String login) {
        return Jwts.builder()
                .subject(login)
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + expirationTime))
                .signWith(key, Jwts.SIG.HS256)
                .compact();
    }

    public String getLoginFromToken(String jwt) {
        var claims = Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(jwt)
                .getPayload();

        if (claims.getExpiration() == null || !StringUtils.hasText(claims.getSubject())) {
            throw new MalformedJwtException("Missing expiration or subject");
        }
        return claims.getSubject();
    }
}
