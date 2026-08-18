package sachin.comp.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(schema = "merchant_ui", name = "oauth_refresh_token")
@Getter
@Setter
public class OAuthRefreshToken {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String tokenHash;

    @Column(nullable = false)
    private String clientId;

    @Column(nullable = false)
    private String tenantId;

    @Column(nullable = false)
    private String userId;

    private LocalDateTime expiresAt;

    private boolean revoked;

    private LocalDateTime createdAt;

    private LocalDateTime revokedAt;

}