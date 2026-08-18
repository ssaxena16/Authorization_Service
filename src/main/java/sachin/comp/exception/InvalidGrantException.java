package sachin.comp.exception;

public class InvalidGrantException extends OAuthException{
    public InvalidGrantException(String message) {
        super(message);
    }
}
