package es.uvigo.esei.dai.hybridserver.parsing;

import es.uvigo.esei.dai.hybridserver.Configuration;
import es.uvigo.esei.dai.hybridserver.controller.InternalServerErrorException;
import es.uvigo.esei.dai.hybridserver.parsing.dom.DOMParsing;
import es.uvigo.esei.dai.hybridserver.parsing.sax.ConfigurationHandler;
import es.uvigo.esei.dai.hybridserver.parsing.sax.SAXParsing;
import org.w3c.dom.Document;
import org.xml.sax.InputSource;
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

public class ParsingUtils {

    //Decide si usa DOM o SAX para validar XML
    private final static boolean useSAX = true;

    /**
     * TODO DOC
     *    // retorna el xml transformado a hmtl, null si no valoda, excepcion si peta
     *
     * @param xmlContent
     * @param xsltContent
     * @param schemaContent
     * @return
     * @throws InternalServerErrorException
     */
    public static String transform(String xmlContent, String xsltContent, String schemaContent) throws InternalServerErrorException {
        return parseValidateAndTransform(xmlContent, xsltContent, schemaContent);
    }


    /**
     * TODO DOC
     *
     * @param reader
     * @param xsdURL
     * @return
     * @throws ParserConfigurationException
     * @throws IOException
     * @throws SAXException
     */
    public static Document loadAndValidateDOM(Reader reader, String xsdURL) throws ParserConfigurationException, IOException, SAXException {
        // Crear un schema a partir del xsd almacenado
        Schema schema = loadSchema(new StreamSource(new File(xsdURL)));
        //Crear el documento DOM
        return DOMParsing.loadAndValidate(reader, schema);
    }


    /**
     * TODO DOC
     *
     * @param reader
     * @param xsdURL
     * @return
     * @throws ParserConfigurationException
     * @throws IOException
     * @throws SAXException
     */
    public static Configuration loadAndValidateSAX(Reader reader, String xsdURL) throws ParserConfigurationException, IOException, SAXException {
        // Crear un schema a partir del xsd almacenado
        Schema schema = loadSchema(new StreamSource(new File(xsdURL)));
        //Parsear con SAX y devolver el Configuration
        //handler para procesar los eventos SAX
        ConfigurationHandler handler = new ConfigurationHandler();
        SAXParsing.loadAndValidate(reader, schema, handler);
        //Si no valida lanza una Exception antes del returl
        return handler.getConfiguration();
    }

    /**
     * todo doc
     *
     * @param xmlContent
     * @param xsltContent
     * @param schemaContent
     * @return
     * @throws InternalServerErrorException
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
     * TODO DOC
     *
     * @param schemaSource
     * @return
     * @throws SAXException
     */
    private static Schema loadSchema(StreamSource schemaSource) throws SAXException {
        // CREACION DEL SCHEMA PARA VALIDAR
        //Factoria de Schemas
        SchemaFactory schemaFactory = SchemaFactory.newInstance(XMLConstants.W3C_XML_SCHEMA_NS_URI);
        //Schema de validacion
        return schemaFactory.newSchema(schemaSource);
    }

    /**
     *
     * @param xmlReader
     * @return
     * @throws ParserConfigurationException
     * @throws IOException
     * @throws SAXException
     */
    private static Source parseAndValidate(Reader xmlReader, Schema schema) throws ParserConfigurationException, IOException, SAXException {
        if (useSAX) {
            //Using SAX
            //El reader se va a usar 2 veces, para parsear y para crear el Source resultante
            // El parser cierra el reader internamente, hay que duplicarlo ANTES de usarlo

            try (StringReader readerCopy = copyReader(xmlReader)) {
                SAXParsing.loadAndValidate(readerCopy, schema, new DefaultHandler());
                //Si no valida salta excepcion antes del return
                return new StreamSource(xmlReader);
            }
        } else {
            //Using DOM
            return new DOMSource(DOMParsing.loadAndValidate(xmlReader, schema));
        }

    }

    /**
     *
     * @param reader
     * @return
     */
    private static StringReader copyReader(Reader reader) throws IOException {
        StringWriter writer = new StringWriter();
        reader.transferTo(writer);
        reader.reset();
        return new StringReader(writer.toString());
    }


    /**
     * TODO DOC
     *
     * @param parsedSource
     * @param xslt
     * @return
     * @throws TransformerException
     * @throws IOException
     */
    private static String transform(Source parsedSource, String xslt) throws TransformerException, IOException {
        // TRANSFORMACION DEL XML A HTML
        //Factoria de Transformers
        TransformerFactory transformerFactory = TransformerFactory.newInstance();
        //Crea un Source con el XSLT
        try (StringReader reader = new StringReader(xslt)) {
            //Transformador
            Transformer transformer = transformerFactory.newTransformer(new StreamSource(reader));
            //Transformacion, se almacena y devuelve el resultado en String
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
