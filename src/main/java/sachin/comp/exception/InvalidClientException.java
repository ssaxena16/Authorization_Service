package sachin.comp.exception;
public class InvalidClientException extends OAuthException {

    public InvalidClientException(String message) {
        super(message);
    }
}