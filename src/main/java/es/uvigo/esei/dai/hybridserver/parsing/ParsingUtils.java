package es.uvigo.esei.dai.hybridserver.parsing;

import es.uvigo.esei.dai.hybridserver.Configuration;
import es.uvigo.esei.dai.hybridserver.InternalServerErrorException;
import es.uvigo.esei.dai.hybridserver.parsing.dom.DOMParsing;
import es.uvigo.esei.dai.hybridserver.parsing.sax.ConfigurationHandler;
import es.uvigo.esei.dai.hybridserver.parsing.sax.SAXParsing;
import org.w3c.dom.Document;
import org.xml.sax.SAXException;
import org.xml.sax.helpers.DefaultHandler;

import javax.xml.XMLConstants;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.transform.Source;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerException;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import javax.xml.transform.stream.StreamSource;
import javax.xml.validation.Schema;
import javax.xml.validation.SchemaFactory;
import java.io.*;

/**
 * This class takes care of all the parsing functionality(validation/parsing/transformation) for both DOM and SAX.
 */
public class ParsingUtils {

    //Decide si usa DOM o SAX para validar XML
    private final static boolean useSAX = true;

    /**
     * This function takes care of validating and converting an XMl file to an HTML one
     *
     * @param xmlContent    Content from the XML file
     * @param xsltContent   Content from the XSLT file
     * @param schemaContent Content from the Schema/XSD file
     * @return Returns the XML file converted to an HTML, null if it's not valid and nothing if it somehow went ka-boom
     * @throws InternalServerErrorException Before it goes ka-put we go ka-boom
     */
    public static String transform(String xmlContent, String xsltContent, String schemaContent) throws InternalServerErrorException {
        return parseValidateAndTransform(xmlContent, xsltContent, schemaContent);
    }

    /**
     * This function takes care of loading and validating the XML file using DOM
     *
     * @param reader The input reader that contains the XML content
     * @param xsdURL The URL where the XSD is located to validate the XML
     * @return Returns a DOM Document instance when the validation is done and valid
     * @throws ParserConfigurationException Before it goes ka-put we go ka-boom
     * @throws IOException                  Before it goes ka-put we go ka-boom
     * @throws SAXException                 When the validation fails
     */
    public static Document loadAndValidateDOM(Reader reader, String xsdURL) throws ParserConfigurationException, IOException, SAXException {
        // Crear un schema a partir del xsd almacenado
        Schema schema = loadSchema(new StreamSource(new File(xsdURL)));
        //Crear el documento DOM
        return DOMParsing.loadAndValidate(reader, schema);
    }

    /**
     * This function takes care of loading and validating the XMl file by using SAX
     *
     * @param reader The input reader that contains the XML content
     * @param xsdURL The URL where the XSD is located to validate the XML
     * @return Returns a Configuration instance if the XML is validated
     * @throws ParserConfigurationException Before it goes ka-put we go ka-boom
     * @throws IOException                  Before it goes ka-put we go ka-boom
     * @throws SAXException                 When the validation fails
     */
    public static Configuration loadAndValidateSAX(Reader reader, String xsdURL) throws ParserConfigurationException, IOException, SAXException {
        // Crear un schema a partir del xsd almacenado
        Schema schema = loadSchema(new StreamSource(new File(xsdURL)));
        //Parsear con SAX y devolver el Configuration
        //handler para procesar los eventos SAX
        ConfigurationHandler handler = new ConfigurationHandler();
        SAXParsing.loadAndValidate(reader, schema, handler);
        //Si no valida lanza una Exception antes del return
        return handler.getConfiguration();
    }

    /**
     * This function takes care of holding the logic for all the validation-parsing-transforming process
     *
     * @param xmlContent    The contents from the XML file
     * @param xsltContent   The contents from the XSD file
     * @param schemaContent The contents from the XSLT file
     * @return Returns an HTML file that is the result for the whole process, or null if validation fails
     * @throws InternalServerErrorException Before it goes ka-put we go ka-boom
     */
    private static String parseValidateAndTransform(String xmlContent, String xsltContent, String schemaContent) throws InternalServerErrorException {
        try (StringReader xmlReader = new StringReader(xmlContent)) {
            // Crear un schema a partir del xsd
            Schema schema;
            try (StringReader schemaReader = new StringReader(schemaContent)) {
                schema = loadSchema(new StreamSource(schemaReader));
            }
            //Obtener un Source parseando y validando el xml
            Source parsedSource = parseAndValidate(xmlReader, schema);

            //transformar el xml parseado y validado
            return transform(parsedSource, xsltContent);

        } catch (TransformerException | IOException | ParserConfigurationException e) {
            throw new InternalServerErrorException();
        } catch (SAXException validationException) {
            return null;
        }
    }

    /**
     * This function takes care of loading the XSD (schema) file to validate the XMLs
     *
     * @param schemaSource The XSD file that we are going to use to create the new schema
     * @return Returns a new instance of {@link Schema}
     * @throws SAXException Before it goes ka-put we go ka-boom
     */
    private static Schema loadSchema(StreamSource schemaSource) throws SAXException {
        // CREACIÓN DEL SCHEMA PARA VALIDAR
        //Factoría de Schemas
        SchemaFactory schemaFactory = SchemaFactory.newInstance(XMLConstants.W3C_XML_SCHEMA_NS_URI);
        //Schema de validación
        return schemaFactory.newSchema(schemaSource);
    }

    /**
     * This function takes care of the validation and parsing of XML files using SAX or DOM
     *
     * @param xmlReader The reader that contains the XML info
     * @param schema    The {@link Schema} instance we are using to validate the XML file
     * @return A source object containing what's needed for the corresponding transformation
     * @throws ParserConfigurationException Before it goes ka-put we go ka-boom
     * @throws IOException                  Before it goes ka-put we go ka-boom
     * @throws SAXException                 When the validation fails
     */
    private static Source parseAndValidate(Reader xmlReader, Schema schema) throws ParserConfigurationException, IOException, SAXException {
        if (useSAX) {
            //Using SAX
            //El reader se va a usar 2 veces, para parsear y para crear el Source resultante
            // El parser cierra el reader internamente, hay que duplicarlo ANTES de usarlo

            try (StringReader readerCopy = copyReader(xmlReader)) {
                SAXParsing.loadAndValidate(readerCopy, schema, new DefaultHandler());
                //Si no valida salta excepción antes del return
                return new StreamSource(xmlReader);
            }
        } else {
            //Using DOM
            return new DOMSource(DOMParsing.loadAndValidate(xmlReader, schema));
        }

    }

    /**
     * This function takes care of grabbing the information from the {@link Reader} so we can use it on other functions
     *
     * @param reader {@link Reader} that contains the XML info
     * @return Returns a {@link StringReader} with the contents of the XML file (a.k.a. The original reader)
     * @throws IOException Before it goes ka-put we go ka-boom
     */
    private static StringReader copyReader(Reader reader) throws IOException {
        try(StringWriter writer = new StringWriter()){
            reader.transferTo(writer);
            reader.reset();
            return new StringReader(writer.toString());
        }
    }

    /**
     * This function takes care of the transformation of the XML to an HTML file
     *
     * @param parsedSource A {@link Source} Instance with the parsed XML (by DOM or SAX)
     * @param xslt         The contents of the XSLT file that will be used for the conversion
     * @return Returns an HTMl file, being the result of the conversion from XML by the XSLT
     * @throws TransformerException Before it goes ka-put we go ka-boom
     * @throws IOException          Before it goes ka-put we go ka-boom
     */
    private static String transform(Source parsedSource, String xslt) throws TransformerException, IOException {
        // TRANSFORMACIÓN DEL XML A HTML
        //Factoría de Transformers
        TransformerFactory transformerFactory = TransformerFactory.newInstance();
        //Crea un Source con el XSLT
        try (StringReader reader = new StringReader(xslt)) {
            //Transformador
            Transformer transformer = transformerFactory.newTransformer(new StreamSource(reader));
            //Transformación, se almacena y devuelve el resultado en String
            try (StringWriter writer = new StringWriter()) {
                transformer.transform(
                        parsedSource,
                        new StreamResult(writer)
                );
                return writer.toString();
            }
        }
    }
}
