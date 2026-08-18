package sachin.comp.dto.request;
public record AuthorizationRequest(

        String responseType,

        String clientId,

        String redirectUri,

        String scope,

        String state,

        String codeChallenge,

        String codeChallengeMethod
) {
}