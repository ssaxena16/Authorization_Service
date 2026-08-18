package sachin.comp.service;

import cn.hutool.core.lang.UUID;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Service;
import org.springframework.web.util.UriComponentsBuilder;
import sachin.comp.dao.MerchantUserRepository;
import sachin.comp.dao.OAuthAuthorizationCodeRepository;
import sachin.comp.dto.request.AuthorizationRequest;
import sachin.comp.entity.MerchantInfo;
import sachin.comp.entity.MerchantUser;
import sachin.comp.entity.OAuthAuthorizationCode;
import sachin.comp.exception.InvalidClientException;
import sachin.comp.exception.InvalidGrantException;
import sachin.comp.exception.UnsupportedGrantTypeException;
import sachin.comp.util.CommonUtils;

import java.io.IOException;
import java.time.LocalDateTime;

@Service
public class AuthorizationService {

    private final ClientService clientService;
    private final OAuthAuthorizationCodeRepository oauthAuthorizationCodeRepository;
    private final MerchantUserRepository merchantUserRepository;

    public AuthorizationService( ClientService clientService, OAuthAuthorizationCodeRepository oauthAuthorizationCodeRepository,
                                 MerchantUserRepository merchantUserRepository) {
             this.clientService = clientService;
             this.oauthAuthorizationCodeRepository = oauthAuthorizationCodeRepository;
             this.merchantUserRepository=merchantUserRepository;
    }

    public void startAuthorization(String responseType, String clientId,  String redirectUri, String scope,
                        String state, String codeChallenge, String codeChallengeMethod, HttpSession session,
                        HttpServletResponse response) throws IOException {


        /*
         * 1. Validate response_type
         */

        if (!"code".equals(responseType)) {

            throw new UnsupportedGrantTypeException(
                    "Only response_type=code is supported"
            );
        }


        /*
         * 2. Validate client
         */

        MerchantInfo client =
                clientService.findMerchantByClientId(
                        clientId
                );


        if (client == null) {

            throw new InvalidClientException(
                    "Invalid client_id"
            );
        }


        /*
         * 3. Validate redirect URI
         */

        if (!client.getRedirectUri()
                .equals(redirectUri)) {

            throw new InvalidClientException(
                    "Invalid redirect URI"
            );
        }


        /*
         * 4. Validate PKCE
         */

        if (codeChallenge == null ||
                codeChallenge.isBlank()) {

            throw new InvalidGrantException(
                    "code_challenge is required"
            );
        }


        if (!"S256".equals(codeChallengeMethod)) {

            throw new InvalidGrantException(
                    "Only S256 is supported"
            );
        }


        /*
         * 5. Check authenticated user
         */

        Object userId =
                session.getAttribute(
                        "AUTHENTICATED_USER"
                );


        /*
         * User not logged in
         *
         * This is useful if somebody directly
         * calls /oauth/authorize.
         */

        if (userId == null) {

            AuthorizationRequest request =
                    new AuthorizationRequest( responseType, clientId,redirectUri,scope,
                            state,codeChallenge, codeChallengeMethod
                    );
            session.setAttribute( "AUTHORIZATION_REQUEST", request
            );

            response.sendRedirect(
                    "http://localhost:3000/login.html"
            );

            return;
        }


        /*
         * 6. User already authenticated
         */

        MerchantUser user =
                merchantUserRepository.findById(
                        Long.valueOf(
                                userId.toString()
                        )
                ).orElse(null);


        if (user == null) {

            throw new InvalidGrantException(
                    "Authenticated user not found"
            );
        }


        /*
         * 7. Create authorization request
         */

        AuthorizationRequest request =
                new AuthorizationRequest(

                        responseType,

                        clientId,

                        redirectUri,

                        scope,

                        state,

                        codeChallenge,

                        codeChallengeMethod
                );


        /*
         * 8. Generate authorization code
         */

        completeAuthorization(

                user,

                request,

                session,

                response
        );
    }


    public void completeAuthorization(

            MerchantUser user,

            AuthorizationRequest request,

            HttpSession session,

            HttpServletResponse response)

            throws IOException {


        /*
         * Generate random authorization code.
         *
         * This RAW value goes to the browser.
         */

        String rawCode = UUID.randomUUID().toString();


        /*
         * Store SHA-256 hash in DB.
         */

        String codeHash =
                CommonUtils.encryptSHA256Algo(
                        rawCode
                );


        OAuthAuthorizationCode authorizationCode =
                new OAuthAuthorizationCode();


        authorizationCode.setCodeHash(
                codeHash
        );


        authorizationCode.setClientId(
                request.clientId()
        );


        authorizationCode.setUserId(
                user.getId().toString()
        );


        authorizationCode.setTenantId(
                user.getTenantId()
        );


        authorizationCode.setRedirectUri(
                request.redirectUri()
        );


        authorizationCode.setScope(
                request.scope()
        );


        authorizationCode.setCodeChallenge(
                request.codeChallenge()
        );


        authorizationCode.setCodeChallengeMethod(
                request.codeChallengeMethod()
        );


        authorizationCode.setExpiresAt(
                LocalDateTime.now()
                        .plusMinutes(15)
        );


        authorizationCode.setUsed(false);


        oauthAuthorizationCodeRepository.save(
                authorizationCode
        );


        /*
         * Redirect browser to callback.html
         */

        String redirectUrl =
                UriComponentsBuilder
                        .fromUriString(
                                request.redirectUri()
                        )
                        .queryParam(
                                "code",
                                rawCode
                        )
                        .queryParam(
                                "state",
                                request.state()
                        )
                        .build()
                        .toUriString();


        /*
         * Remove temporary OAuth request
         */

        session.removeAttribute(
                "AUTHORIZATION_REQUEST"
        );


        /*
         * Browser will navigate to callback.html
         */

        response.sendRedirect(
                redirectUrl
        );
    }
}