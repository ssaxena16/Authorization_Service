package sachin.comp.controller;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import sachin.comp.dto.request.ClientRegistrationRequest;
import sachin.comp.dto.request.JwtAuthenticationDetails;
import sachin.comp.dto.request.TokenRequest;
import sachin.comp.dto.response.TokenResponse;
import sachin.comp.exception.UnsupportedGrantTypeException;
import sachin.comp.service.AuthorizationService;
import sachin.comp.service.ClientRegistrationService;
import sachin.comp.service.TokenService;

import java.io.IOException;

@Controller
@RequestMapping("oauth")
public class OauthController {
    private final  ClientRegistrationService clientRegistrationService;
    private final TokenService tokenService;
    private final AuthorizationService authorizationService;
    public OauthController(ClientRegistrationService clientRegistrationService, TokenService tokenService,
                           AuthorizationService authorizationService) {
          this.clientRegistrationService = clientRegistrationService;
          this.tokenService = tokenService;
          this.authorizationService = authorizationService;
    }
    @PostMapping("/registration")
    public ResponseEntity<Object> oauthClientRegistration(@RequestHeader("x-tenantId") String tenantId, @RequestBody ClientRegistrationRequest clientRegistrationDTO) {
          return  clientRegistrationService.oauthClientRegistration(tenantId, clientRegistrationDTO);
    }

    @PostMapping(value = "/token", consumes = MediaType.APPLICATION_FORM_URLENCODED_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<TokenResponse> token(@Valid @ModelAttribute TokenRequest request) {

        return switch (request.grantType()) {

            case "client_credentials" ->
                    ResponseEntity.ok(
                            tokenService.generateClientCredentialsToken(request)
                    );

            case "authorization_code" ->
                    ResponseEntity.ok(
                            tokenService.exchangeAuthorizationCode(request)
                    );

            case "refresh_token" ->
                    ResponseEntity.ok(
                            tokenService.refreshAccessToken(request)
                    );

            default ->
                    throw new UnsupportedGrantTypeException(
                            "Unsupported grant type: "
                                    + request.grantType()
                    );
        };
    }

    @GetMapping("/validateToken")
    public ResponseEntity<Object> validateToken(Authentication authentication) {
        String clientId = authentication.getName();

        JwtAuthenticationDetails details =
                (JwtAuthenticationDetails) authentication.getDetails();

        String tenantId = details.tenantId();

        String jti = details.jti();
        return ResponseEntity.ok(
                "Client: " + clientId +
                        ", Tenant: " + tenantId
        );
    }


    @GetMapping("/authorize")
    public void authorize( @RequestParam( name = "response_type") String responseType,
                           @RequestParam(name = "client_id") String clientId,
                           @RequestParam(name = "redirect_uri") String redirectUri,
                           @RequestParam(name = "scope", required = false)String scope,
                           @RequestParam(name = "state") String state,
                           @RequestParam(name = "code_challenge") String codeChallenge,
                           @RequestParam(name = "code_challenge_method") String codeChallengeMethod,
                           HttpSession session, HttpServletResponse response)throws IOException {
        authorizationService.startAuthorization( responseType,clientId, redirectUri, scope, state,
                   codeChallenge,codeChallengeMethod,session,response
        );
    }

}
