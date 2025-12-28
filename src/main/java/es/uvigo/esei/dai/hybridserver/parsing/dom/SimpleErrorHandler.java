package es.uvigo.esei.dai.hybridserver.parsing.dom;

import org.xml.sax.ErrorHandler;
import org.xml.sax.SAXException;
import org.xml.sax.SAXParseException;

/**
 * TODO DOC
 * NECESARIO DE IMPLEMENTAR POR DEFECTO EL PARSER NO PETA SI FALLA LA VALIDACION
 */
public class SimpleErrorHandler implements ErrorHandler {
    @Override
    public void warning(SAXParseException exception)
            throws SAXException {
        throw exception;
    }

    @Override
    public void fatalError(SAXParseException exception)
            throws SAXException {
        throw exception;
    }

    @Override
    public void error(SAXParseException exception)
            throws SAXException {
        throw exception;
    }

}
