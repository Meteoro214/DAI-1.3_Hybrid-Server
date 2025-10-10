package es.uvigo.esei.dai.hybridserver.controller;

/**
 * Created.
 * Exception for a controller to throw when an error occurs.
 */

public class InternalServerErrorException extends RuntimeException {
    public InternalServerErrorException(String message) {
        super(message);
    }

    public InternalServerErrorException() {
        super();
    }
}
