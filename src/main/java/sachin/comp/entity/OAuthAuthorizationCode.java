package sachin.comp.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(schema = "merchant_ui", name = "oauth_authorization_code")
@Getter
@Setter
public class OAuthAuthorizationCode {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String codeHash;

    private String clientId;

    private String userId;

    private String tenantId;

    private String redirectUri;

    private String scope;

    private String codeChallenge;

    private String codeChallengeMethod;

    private LocalDateTime expiresAt;

    private boolean used;
}