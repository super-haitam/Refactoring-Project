package coffeeshop.service;


//Throw by a service caught by the AppController
public class ValidationException extends RuntimeException {
    public ValidationException(String message) {
        super(message);
    }
}
