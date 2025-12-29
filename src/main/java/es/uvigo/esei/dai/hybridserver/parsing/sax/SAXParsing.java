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

public class SAXParsing {

    public static void loadAndValidate(Reader content, Schema schema, ContentHandler handler)
            throws ParserConfigurationException, SAXException, IOException {

        // Parsing y validacion del xml

        //Factoria de parsers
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
