package sachin.comp.advice;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import sachin.comp.dto.response.OAuthErrorResponse;
import sachin.comp.exception.InvalidClientException;
import sachin.comp.exception.InvalidClientRegistrationException;
import sachin.comp.exception.InvalidGrantException;
import sachin.comp.exception.UnsupportedGrantTypeException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(InvalidClientException.class)
    public ResponseEntity<OAuthErrorResponse> handleInvalidClient(
            InvalidClientException ex) {

        return ResponseEntity
                .status(HttpStatus.UNAUTHORIZED)
                .body(
                        new OAuthErrorResponse(
                                "invalid_client",
                                ex.getMessage()
                        )
                );
    }

    @ExceptionHandler(InvalidGrantException.class)
    public ResponseEntity<OAuthErrorResponse> handleInvalidGrant(
            InvalidGrantException ex) {

        return ResponseEntity
                .badRequest()
                .body(
                        new OAuthErrorResponse(
                                "invalid_grant",
                                ex.getMessage()
                        )
                );
    }

    @ExceptionHandler(UnsupportedGrantTypeException.class)
    public ResponseEntity<OAuthErrorResponse>
    handleUnsupportedGrant(
            UnsupportedGrantTypeException ex) {

        return ResponseEntity
                .badRequest()
                .body(
                        new OAuthErrorResponse(
                                "unsupported_grant_type",
                                ex.getMessage()
                        )
                );
    }

    @ExceptionHandler(InvalidClientRegistrationException.class)
    public ResponseEntity<OAuthErrorResponse> invalidClientRegistration(
            InvalidClientRegistrationException ex) {

        return ResponseEntity
                .status(HttpStatus.UNAUTHORIZED)
                .body(
                        new OAuthErrorResponse(
                                "invalid_registration",
                                ex.getMessage()
                        )
                );
    }

    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<OAuthErrorResponse> handleBadCredentials(
            BadCredentialsException ex) {

        return ResponseEntity
                .status(HttpStatus.UNAUTHORIZED)
                .body(
                        new OAuthErrorResponse(
                                "bad_credentials",
                                ex.getMessage()
                        )
                );
    }
}