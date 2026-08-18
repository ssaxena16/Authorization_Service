package sachin.comp.dao;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import sachin.comp.entity.OAuthRefreshToken;

import java.util.Optional;

@Repository
public interface OAuthRefreshTokenRepository
        extends JpaRepository<OAuthRefreshToken, Long> {

    Optional<OAuthRefreshToken>  findByTokenHash(String tokenHash);
}