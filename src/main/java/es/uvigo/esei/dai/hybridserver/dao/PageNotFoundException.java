package es.uvigo.esei.dai.hybridserver.dao;

/**
 *
 */
public class PageNotFoundException extends Exception {
    public PageNotFoundException(String message) {
        super(message);
    }

    public PageNotFoundException() {
        super();
    }
}
