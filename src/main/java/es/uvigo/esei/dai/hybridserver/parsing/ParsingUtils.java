package es.uvigo.esei.dai.hybridserver.parsing;

import es.uvigo.esei.dai.hybridserver.controller.InternalServerErrorException;
import es.uvigo.esei.dai.hybridserver.parsing.dom.DOMParser;
import org.w3c.dom.Document;
import org.xml.sax.SAXException;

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
        return DOMParser.loadAndValidate(reader, schema);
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
        try {
            // Crear un schema a partir del xsd
            Schema schema;
            try (StringReader reader = new StringReader(schemaContent)) {
                schema = loadSchema(new StreamSource(reader));
            }
            //Obtener un Source parseando y validando el xml
            Source parsedSource = parseAndValidate(xmlContent, schema);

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
     * @param xmlContent
     * @return
     * @throws ParserConfigurationException
     * @throws IOException
     * @throws SAXException
     */
    private static Source parseAndValidate(String xmlContent, Schema schema) throws ParserConfigurationException, IOException, SAXException {
        //Using DOM
        try (StringReader reader = new StringReader(xmlContent)) {
            return new DOMSource(DOMParser.loadAndValidate(reader, schema));
        }

        //Using SAX
        // TODO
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
