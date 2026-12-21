package ro.alexandru.marketplace.exceptions;

// 403: you are logged in, but this thing is not yours (e.g. another seller's product)
public class ForbiddenException extends RuntimeException {

    public ForbiddenException(String message) {
        super(message);
    }
}