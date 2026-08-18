package sachin.comp.service;

import org.springframework.stereotype.Service;
import sachin.comp.dao.OAuthRefreshTokenRepository;
import sachin.comp.entity.OAuthRefreshToken;
import sachin.comp.util.CommonUtils;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class RefreshTokenService {

    private final OAuthRefreshTokenRepository repository;

    public RefreshTokenService(
            OAuthRefreshTokenRepository repository) {

        this.repository = repository;
    }

    public String generate(
            String tenantId,
            String clientId,
            String userId) {

        // Generate random raw token
        String rawToken =
                UUID.randomUUID().toString()
                        + UUID.randomUUID();

        // Hash it before storing
        String tokenHash =
                CommonUtils.encryptSHA256Algo(rawToken);

        OAuthRefreshToken refreshToken =
                new OAuthRefreshToken();

        refreshToken.setTokenHash(tokenHash);
        refreshToken.setTenantId(tenantId);
        refreshToken.setClientId(clientId);
        refreshToken.setUserId(userId);

        refreshToken.setCreatedAt(
                LocalDateTime.now()
        );

        refreshToken.setExpiresAt(
                LocalDateTime.now()
                        .plusDays(30)
        );

        refreshToken.setRevoked(false);

        repository.save(refreshToken);

        // Return RAW token to client
        return rawToken;
    }
}
