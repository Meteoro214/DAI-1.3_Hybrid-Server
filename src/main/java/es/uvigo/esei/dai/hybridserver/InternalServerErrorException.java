package es.uvigo.esei.dai.hybridserver;

/**
 * Created.
 * Exception for a controller to throw when an error occurs.
 */
public class InternalServerErrorException extends Exception {

    //Posiblemente usado por SOAP internamente?
    public InternalServerErrorException(String message) {
        super(message);
    }

    public InternalServerErrorException() {
        super();
    }

}
