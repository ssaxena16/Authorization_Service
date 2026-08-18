package sachin.comp.dto.response;

public record LoginResponse(boolean authenticated,
                            String username,
                            String merchantId,
                            String message) {
}
