package es.uvigo.esei.dai.hybridserver.parsing.sax;

import es.uvigo.esei.dai.hybridserver.parsing.SimpleErrorHandler;
import org.xml.sax.ContentHandler;
import org.xml.sax.InputSource;
import org.xml.sax.SAXException;
import org.xml.sax.XMLReader;

import javax.xml.parsers.ParserConfigurationException;
import javax.xml.parsers.SAXParser;
import javax.xml.parsers.SAXParserFactory;
import javax.xml.validation.Schema;
import java.io.IOException;
import java.io.Reader;

/**
 * Contains Utility methods to parse with SAX.
 */
public class SAXParsing {

    /**
     * Parses the file contained in content, and validates it with schema.
     * Parsing will be done according to the handler used
     *
     * @param content An XML file to be parsed and validated, passes as a reader
     * @param schema The XSD used to validate, passes as a Schema object
     * @param handler The ContentHandler to parse the file. Use DefaultHandler if you only want to validate
     * @throws ParserConfigurationException if something went really wrong (won´t happen)
     * @throws IOException if something went wrong (may happen if the Reader is closed)
     * @throws SAXException if Validation fails
     */
    public static void loadAndValidate(Reader content, Schema schema, ContentHandler handler)
            throws ParserConfigurationException, SAXException, IOException {
        // Parsing y validación del xml

        //Factoría de parsers
        final SAXParserFactory parserFactory = SAXParserFactory.newInstance();
        parserFactory.setValidating(false);
        parserFactory.setNamespaceAware(true); //Necesario
        parserFactory.setSchema(schema);

        //Construye el parser
        final SAXParser parser = parserFactory.newSAXParser();
        final XMLReader xmlReader = parser.getXMLReader();
        //Añade el content handler a usar
        xmlReader.setContentHandler(handler);
        xmlReader.setErrorHandler(new SimpleErrorHandler()); //No probado sin, seguramente necesario

        // Parsing
        xmlReader.parse(new InputSource(content)); // .parse() cierra el stream
    }

}
