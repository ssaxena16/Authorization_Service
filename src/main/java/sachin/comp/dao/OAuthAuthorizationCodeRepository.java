package sachin.comp.dao;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import sachin.comp.entity.OAuthAuthorizationCode;

import java.util.Optional;

@Repository
public interface OAuthAuthorizationCodeRepository extends JpaRepository<OAuthAuthorizationCode, Long> {
        Optional<OAuthAuthorizationCode> findByCodeHash(String codeHash);
}
