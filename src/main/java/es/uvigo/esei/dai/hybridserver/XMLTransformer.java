package es.uvigo.esei.dai.hybridserver;

import es.uvigo.esei.dai.hybridserver.controller.InternalServerErrorException;
import org.w3c.dom.Document;
import org.xml.sax.InputSource;
import org.xml.sax.SAXException;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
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
import java.io.IOException;
import java.io.StringReader;
import java.io.StringWriter;

public class XMLTransformer {

    public XMLTransformer() {
    }

    /**
     * TODO DOC
     * retorna el xml transformado a hmtl, null si no valoda, excepcion si peta
     *
     * @return
     */
    public String transform(String xml, String xslt, String xsd) throws InternalServerErrorException {
        //return this.parseXMLWithSAX(xml, xslt, xsd);
        return this.parseXMLWithDOM(xml, xslt, xsd);
    }


    private Schema loadSchema(String xsd) throws SAXException {
        // CREACION DEL SCHEMA PARA VALIDAR
        //Factoria de Schemas
        SchemaFactory schemaFactory = SchemaFactory.newInstance(XMLConstants.W3C_XML_SCHEMA_NS_URI);

        //Schema de validacion
        try (StringReader reader = new StringReader(xsd)) {
            return schemaFactory.newSchema(new StreamSource(reader));
        }
    }

    /**
     *
     * @param xml
     * @param xslt
     * @param xsd
     */
    private String parseXMLWithDOM(String xml, String xslt, String xsd) throws InternalServerErrorException {
        try {
            // CREACION DEL SCHEMA PARA VALIDAR
            Schema schema = loadSchema(xsd);

            // PARSING Y VALIDACION DEL XML

            //Factoria de DocumentBuilders
            DocumentBuilderFactory builderFactory = DocumentBuilderFactory.newInstance();
            builderFactory.setValidating(false); //Not needed, defaults to false
            builderFactory.setNamespaceAware(true);
            builderFactory.setSchema(schema);

            //Builder de Document
            DocumentBuilder documentBuilder = builderFactory.newDocumentBuilder();

            try (StringReader reader = new StringReader(xml)) {
                Document parsedDocument = documentBuilder.parse(new InputSource(reader));
                //Transforma el XML procesado mediante el xslt
                return this.transform(new DOMSource(parsedDocument), xslt);
            }
        } catch (TransformerException | IOException | ParserConfigurationException e) {
            throw new InternalServerErrorException();
        } catch (SAXException validationException) {
            return null;
        }
    }

    /**
     *
     * @param xml
     * @param xslt
     * @param xsd
     */
    private String parseXMLWithSAX(String xml, String xslt, String xsd) {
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
    private String transform(Source parsedSource, String xslt) throws TransformerException, IOException {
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
