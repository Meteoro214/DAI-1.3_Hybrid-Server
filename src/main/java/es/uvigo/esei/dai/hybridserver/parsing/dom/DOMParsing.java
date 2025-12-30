package es.uvigo.esei.dai.hybridserver.parsing.dom;

import es.uvigo.esei.dai.hybridserver.parsing.SimpleErrorHandler;
import org.w3c.dom.Document;
import org.xml.sax.InputSource;
import org.xml.sax.SAXException;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.validation.Schema;
import java.io.IOException;
import java.io.Reader;

/**
 * Contains Utility methods to parse with DOM.
 */
public class DOMParsing {

    /**
     * Parses the file contained in content, and validates it with schema.
     * Returns the document generated from content
     *
     * @param content An XML file to be parsed and validated, passes as a reader
     * @param schema The XSD used to validate, passes as a Schema object
     * @return The XML, parsed as a Document
     * @throws ParserConfigurationException if something went really wrong (won´t happen)
     * @throws IOException if something went wrong (may happen if the Reader is closed)
     * @throws SAXException if Validation fails
     */
    public static Document loadAndValidate(Reader content, Schema schema) throws ParserConfigurationException, IOException, SAXException {
        // PARSING Y VALIDACIÓN DEL XML

        //Factoría de DocumentBuilders
        DocumentBuilderFactory builderFactory = DocumentBuilderFactory.newInstance();

        //Configura la factoría
        builderFactory.setValidating(false); //Not needed, defaults to false
        builderFactory.setNamespaceAware(true);
        builderFactory.setSchema(schema);

        //Builder de Document
        DocumentBuilder documentBuilder = builderFactory.newDocumentBuilder();
        //NECESARIO, por defecto el parser devuelve un árbol aunque no cumpla el schema
        documentBuilder.setErrorHandler(new SimpleErrorHandler());
        //Parsea el documento
        return documentBuilder.parse(new InputSource(content)); //posiblemente, cierre el reader, pero no se usa más
    }

}

