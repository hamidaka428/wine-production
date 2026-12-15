package bg.tuvarna.wine.service;

public class ValidationException extends RuntimeException {

    public ValidationException(String message) {
        super(message);
    }
}