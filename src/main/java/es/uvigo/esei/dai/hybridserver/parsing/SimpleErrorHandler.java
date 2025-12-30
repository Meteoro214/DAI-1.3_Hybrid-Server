package es.uvigo.esei.dai.hybridserver.parsing;

import org.xml.sax.ErrorHandler;
import org.xml.sax.SAXException;
import org.xml.sax.SAXParseException;

/**
 * This class takes care of handling the error that can occur during SAX parsing.
 * This is needed as the parser won't crash if an error occurs during parsing/validation.
 */
public class SimpleErrorHandler implements ErrorHandler {
    /**
     * This function takes care of creating an exception that tells you a warning got thrown during the parsing.
     *
     * @param exception The warning information encapsulated in a {@link SAXParseException}.
     * @throws SAXException Before it goes ka-put we go ka-boom
     */
    @Override
    public void warning(SAXParseException exception) throws SAXException {
        throw exception;
    }

    /**
     * This function takes care of creating an exception that tells you a fatal error occurred during the parsing.
     *
     * @param exception The error information encapsulated in a {@link SAXParseException}.
     * @throws SAXException Before it goes ka-put we go ka-boom
     */
    @Override
    public void fatalError(SAXParseException exception)
            throws SAXException {
        throw exception;
    }

    /**
     *  This function takes care of creating an exception that tells you an error occurred during the parsing.
     *
     * @param exception The error information encapsulated in a {@link SAXParseException}.
     * @throws SAXException Before it goes ka-put we go ka-boom
     */
    @Override
    public void error(SAXParseException exception)
            throws SAXException {
        throw exception;
    }

}
