package sachin.comp.dto.request;

import jakarta.validation.constraints.NotNull;

public record ClientRegistrationRequest(@NotNull(message = "Checksum cannot be null") String checksum) {
}