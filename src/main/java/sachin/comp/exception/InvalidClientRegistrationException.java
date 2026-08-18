package sachin.comp.exception;

public class InvalidClientRegistrationException extends OAuthException{
    public InvalidClientRegistrationException(String message) {
        super(message);
    }
}
