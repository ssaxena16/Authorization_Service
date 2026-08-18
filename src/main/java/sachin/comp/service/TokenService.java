package sachin.comp.service;

import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;
import sachin.comp.dao.OAuthAccessTokenRepository;
import sachin.comp.dao.OAuthAuthorizationCodeRepository;
import sachin.comp.dao.OAuthRefreshTokenRepository;
import sachin.comp.dto.request.TokenRequest;
import sachin.comp.dto.response.TokenResponse;
import sachin.comp.entity.MerchantInfo;
import sachin.comp.entity.OAuthAccessToken;
import sachin.comp.entity.OAuthAuthorizationCode;
import sachin.comp.entity.OAuthRefreshToken;
import sachin.comp.exception.InvalidGrantException;
import sachin.comp.exception.OAuthException;
import sachin.comp.util.CommonUtils;

import java.time.LocalDateTime;
import java.util.Base64;
import java.util.UUID;
@Service
public class TokenService {
    private final ClientService clientService;
    private final JwtTokenService jwtTokenService;
    private final OAuthAccessTokenRepository oauthAccessTokenRepository;
    private final OAuthAuthorizationCodeRepository oAuthAuthorizationCodeRepository;
    private final RefreshTokenService refreshTokenService;
    private final OAuthRefreshTokenRepository oAuthRefreshTokenRepository;

    public TokenService( ClientService clientService, JwtTokenService jwtTokenService,
                         OAuthAccessTokenRepository oauthAccessTokenRepository, OAuthAuthorizationCodeRepository oAuthAuthorizationCodeRepository,
                         RefreshTokenService refreshTokenService, OAuthRefreshTokenRepository oAuthRefreshTokenRepository) {
            this.clientService = clientService;
            this.jwtTokenService = jwtTokenService;
            this.oauthAccessTokenRepository = oauthAccessTokenRepository;
            this.oAuthAuthorizationCodeRepository = oAuthAuthorizationCodeRepository;
            this.refreshTokenService = refreshTokenService;
            this.oAuthRefreshTokenRepository = oAuthRefreshTokenRepository;
    }
    public TokenResponse generateClientCredentialsToken( TokenRequest request) {

        // 1. Validate client
        MerchantInfo merchant =
                clientService.authenticateClient(
                        request.clientId(),
                        request.clientSecret()
                );

        // 2. Check OAuth enabled
        if (!Boolean.TRUE.equals(merchant.getOauthEnable())) {
            throw new OAuthException(
                    "OAuth is not enabled for this client"
            );
        }

        // 3. Generate access token
        String accessToken =
                jwtTokenService.generateAccessToken(
                        merchant.getTenantId(),
                        merchant.getClientId(),
                        null
                );
        // 4. Save Access token in DB

        saveAccessToken(merchant, accessToken);

        return new TokenResponse(
                accessToken,
                null,
                "Bearer",
                3600
        );
    }

    private void saveAccessToken(MerchantInfo merchant, String accessToken) {
        OAuthAccessToken token = new OAuthAccessToken();
        String jti = UUID.randomUUID().toString();
        token.setClientId(merchant.getClientId());
        token.setTenantId(merchant.getTenantId());
        token.setJti(jti);
        token.setTokenHash(
                CommonUtils.encryptSHA256Algo(accessToken)
        );
        token.setCreatedAt(LocalDateTime.now()  );
        token.setExpiresAt(
                LocalDateTime.now().plusSeconds(3600)
        );

        token.setRevoked(false);

        oauthAccessTokenRepository.save(token);
    }


    @Transactional
    public TokenResponse exchangeAuthorizationCode(
            TokenRequest request) {

        /*
         * 1. Authenticate client
         */

        MerchantInfo client =
                clientService.authenticateClient(
                        request.clientId(),
                        request.clientSecret()
                );

        /*
         * 2. Hash authorization code
         */

        String codeHash =
                CommonUtils.encryptSHA256Algo(
                        request.code()
                );

        /*
         * 3. Find authorization code
         */

        OAuthAuthorizationCode authCode =
                oAuthAuthorizationCodeRepository
                        .findByCodeHash(codeHash)
                        .orElseThrow(() ->
                                new InvalidGrantException(
                                        "Invalid authorization code"
                                ));

        /*
         * 4. Check client
         */

        if (!authCode.getClientId()
                .equals(client.getClientId())) {

            throw new InvalidGrantException(
                    "Authorization code does not belong to client"
            );
        }

        /*
         * 5. Check redirect URI
         */

        if (!authCode.getRedirectUri()
                .equals(request.redirectUri())) {

            throw new InvalidGrantException(
                    "Invalid redirect URI"
            );
        }

        /*
         * 6. Check expiry
         */

        if (authCode.getExpiresAt()
                .isBefore(LocalDateTime.now())) {

            throw new InvalidGrantException(
                    "Authorization code expired"
            );
        }

        /*
         * 7. Check single-use
         */

        if (authCode.isUsed()) {

            throw new InvalidGrantException(
                    "Authorization code already used"
            );
        }

        /*
         * 8. Validate PKCE
         */

        validatePkce(
                request.codeVerifier(),
                authCode.getCodeChallenge()
        );

        /*
         * 9. Mark authorization code used
         */

        authCode.setUsed(true);

        oAuthAuthorizationCodeRepository.save(authCode);

        /*
         * 10. Generate access token
         */

        String jti =
                UUID.randomUUID().toString();

        String accessToken =
                jwtTokenService.generateAccessToken(
                        authCode.getTenantId(),
                        authCode.getClientId(),
                        authCode.getUserId()
                );
        saveAccessToken(client, accessToken);

        /*
         * 11. Generate refresh token
         */

        String refreshToken =
                refreshTokenService.generate(
                        authCode.getTenantId(),
                        authCode.getClientId(),
                        authCode.getUserId()
                );

        return new TokenResponse(
                accessToken,
                refreshToken,
                "Bearer",
                3600
        );
    }

    private void validatePkce(
            String codeVerifier,
            String expectedChallenge) {

        String actualChallenge =
                Base64.getUrlEncoder()
                        .withoutPadding()
                        .encodeToString(
                                CommonUtils.shaAlgo256(
                                        codeVerifier
                                )
                        );

        if (!actualChallenge.equals(
                expectedChallenge)) {

            throw new InvalidGrantException(
                    "Invalid PKCE code verifier"
            );
        }
    }

    @Transactional
    public TokenResponse refreshAccessToken(
            TokenRequest request) {

        // 1. Authenticate client

        MerchantInfo client =
                clientService.authenticateClient(
                        request.clientId(),
                        request.clientSecret()
                );

        // 2. Validate refresh token exists

        if (request.refreshToken() == null ||
                request.refreshToken().isBlank()) {

            throw new InvalidGrantException(
                    "Refresh token is required"
            );
        }

        // 3. Hash incoming refresh token

        String tokenHash =
                CommonUtils.encryptSHA256Algo(
                        request.refreshToken()
                );

        // 4. Find refresh token

        OAuthRefreshToken storedToken =
                oAuthRefreshTokenRepository
                        .findByTokenHash(tokenHash)
                        .orElseThrow(() ->
                                new InvalidGrantException(
                                        "Invalid refresh token"
                                ));

        // 5. Check client

        if (!storedToken.getClientId()
                .equals(client.getClientId())) {

            throw new InvalidGrantException(
                    "Refresh token does not belong to client"
            );
        }

        // 6. Check revoked

        if (storedToken.isRevoked()) {

            throw new InvalidGrantException(
                    "Refresh token has been revoked"
            );
        }

        // 7. Check expiry

        if (storedToken.getExpiresAt()
                .isBefore(LocalDateTime.now())) {

            throw new InvalidGrantException(
                    "Refresh token expired"
            );
        }

        // 8. Revoke old refresh token

        storedToken.setRevoked(true);

        storedToken.setRevokedAt(
                LocalDateTime.now()
        );

        oAuthRefreshTokenRepository.save(
                storedToken
        );

        // 9. Generate new access token

        String jti =
                UUID.randomUUID().toString();

        String accessToken =
                jwtTokenService.generateAccessToken(
                        storedToken.getTenantId(),
                        storedToken.getClientId(),
                        storedToken.getUserId()

                );
        saveAccessToken(client, accessToken);

        // 10. Generate NEW refresh token

        String newRefreshToken =
                refreshTokenService.generate(
                        storedToken.getTenantId(),
                        storedToken.getClientId(),
                        storedToken.getUserId()
                );

        // 11. Return both

        return new TokenResponse(
                accessToken,
                newRefreshToken,
                "Bearer",
                3600
        );
    }
}
