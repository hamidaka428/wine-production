package bg.tuvarna.wine.service;

public class AuthException extends RuntimeException {

    public AuthException(String message) {
        super(message);
    }
}