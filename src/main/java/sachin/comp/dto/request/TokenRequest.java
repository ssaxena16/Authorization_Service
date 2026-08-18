package sachin.comp.dto.request;

import jakarta.validation.constraints.NotBlank;

public record TokenRequest(

        @NotBlank(message = "grant_type is required")
        String grantType,

        String clientId,

        String clientSecret,

        String code,

        String redirectUri,

        String codeVerifier,

        String refreshToken
) {
}
