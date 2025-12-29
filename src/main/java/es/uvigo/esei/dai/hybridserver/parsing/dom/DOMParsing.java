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

public class DOMParsing {

    public static Document loadAndValidate(Reader content, Schema schema) throws ParserConfigurationException, IOException, SAXException {
        // PARSING Y VALIDACION DEL XML

        //Factoria de DocumentBuilders
        DocumentBuilderFactory builderFactory = DocumentBuilderFactory.newInstance();

        //Configura la factoria
        builderFactory.setValidating(false); //Not needed, defaults to false
        builderFactory.setNamespaceAware(true);
        builderFactory.setSchema(schema);

        //Builder de Document
        DocumentBuilder documentBuilder = builderFactory.newDocumentBuilder();
        //NECESARIO, por defecto el parser devuelve un arbol aunque no cumpla el schema
        documentBuilder.setErrorHandler(new SimpleErrorHandler());
        //Parsea el documento
        return documentBuilder.parse(new InputSource(content)); //posiblemente cierre el reader, pero no se usa mas
    }

}

