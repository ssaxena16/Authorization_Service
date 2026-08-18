package sachin.comp.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(schema = "merchant_ui", name = "merchant_info")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MerchantInfo {

    @Id
    @Column(name = "tenant_id", nullable = false, length = 100)
    private String tenantId;

    @Column(name = "merchant_name", nullable = false, length = 255)
    private String merchantName;

    @Column(name = "client_id", nullable = false, unique = true, length = 255)
    private String clientId;

    @Column(name = "secret_id", length = 255)
    private String secretId;

    @Column(name = "client_salt", nullable = false, length = 255)
    private String clientSalt;

    @Column(
            name = "created_on",
            nullable = false,
            updatable = false
    )
    private LocalDateTime createdOn;

    @Column(name = "modified_on", nullable = false)
    private LocalDateTime modifiedOn;

    @Column(name = "is_oauth_enable", nullable = false)
    private Boolean oauthEnable = false;

    @Column(name = "redirect_uri")
    private String redirectUri;

    @PrePersist
    protected void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        createdOn = now;
        modifiedOn = now;
    }

    @PreUpdate
    protected void onUpdate() {
        modifiedOn = LocalDateTime.now();
    }
}
