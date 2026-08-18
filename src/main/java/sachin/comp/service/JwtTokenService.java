package sachin.comp.service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.time.Instant;
import java.util.Date;

@Service
public class JwtTokenService {

    private final SecretKey secretKey;

    public JwtTokenService(SecretKey secretKey) {
        this.secretKey = secretKey;
    }

    public String generateAccessToken(
            String tenantId,
            String clientId,
            String userId) {

        Instant now = Instant.now();

        return Jwts.builder()
                .subject(
                        userId != null
                                ? userId
                                : clientId
                )
                .claim("tenant_id", tenantId)
                .claim("client_id", clientId)
                .issuedAt(Date.from(now))
                .expiration(
                        Date.from(
                                now.plusSeconds(3600)
                        )
                )
                .signWith(secretKey)
                .compact();
    }

    public Claims validateToken(String token) {

        return Jwts.parser()
                .verifyWith(secretKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}