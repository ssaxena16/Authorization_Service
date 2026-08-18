package sachin.comp.dto.request;
public record JwtAuthenticationDetails(
        String clientId,
        String tenantId,
        String jti
) {
}