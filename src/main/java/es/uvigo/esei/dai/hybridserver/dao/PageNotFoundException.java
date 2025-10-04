package es.uvigo.esei.dai.hybridserver.dao;

/**
 * Created.
 * Exception for a DAO to throw when a requested page does not exist.
 */
public class PageNotFoundException extends Exception {
    public PageNotFoundException(String message) {
        super(message);
    }

    public PageNotFoundException() {
        super();
    }
}
