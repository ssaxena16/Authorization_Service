package sachin.comp.dao;
import org.springframework.data.jpa.repository.JpaRepository;
import sachin.comp.entity.OAuthAccessToken;

import java.util.Optional;

public interface OAuthAccessTokenRepository extends JpaRepository<OAuthAccessToken, Long> {

    Optional<OAuthAccessToken> findByJti(String jti);

    Optional<OAuthAccessToken> findByTokenHash(String tokenHash);

    void deleteByExpiresAtBefore(
            java.time.LocalDateTime dateTime
    );
}