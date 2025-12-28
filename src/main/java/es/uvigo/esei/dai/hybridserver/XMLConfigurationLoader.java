/**
 * HybridServer
 * Copyright (C) 2025 Miguel Reboiro-Jato
 * <p>
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 * <p>
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 * <p>
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>.
 */
package es.uvigo.esei.dai.hybridserver;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;
import org.xml.sax.InputSource;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamSource;
import javax.xml.validation.Schema;
import javax.xml.validation.SchemaFactory;
import java.io.File;
import java.io.Reader;
import java.io.StringReader;
import java.util.ArrayList;
import java.util.List;

/**
 * TODO Implement
 * This class takes care of converting the Configuration XML into a Configuration instance so we can load the server with said config
 */
public class XMLConfigurationLoader {

    private final String xsdURL = "configuration.xsd";

    /**
     * This function creates an instance of Configuration with the info provided by the reader (XML file)
     *
     * @param reader The reader that has the XML info
     * @return Returns a Configuration instance with all the info provided by the input reader
     * @throws Exception before something goes ka-put we go ka-boom
     */
    public Configuration load(Reader reader) throws Exception {
        //return this.loadWithSAX(reader);
        return this.loadWithDOM(reader);
    }

    /**
     * This function takes care of loading the XML file using DOM
     * @param reader The reader that has the XML info
     * @return Returns a Configuration instance with all the info provided by the input reader
     * @throws Exception before something goes ka-put, we go ka-boom
     */
    private Configuration loadWithDOM(Reader reader) throws Exception {
        // CREACION DEL SCHEMA PARA VALIDAR
        Schema schema = loadSchema();
        // PARSING Y VALIDACION DEL XML

        //Factoria de DocumentBuilders
        DocumentBuilderFactory builderFactory = DocumentBuilderFactory.newInstance();
        builderFactory.setValidating(false); //Not needed, defaults to false
        builderFactory.setNamespaceAware(true);
        builderFactory.setSchema(schema);

        //Builder de Document
        DocumentBuilder documentBuilder = builderFactory.newDocumentBuilder();

        Document parsedConfig = documentBuilder.parse(new InputSource(reader));
        return parseFromDocument(parsedConfig);
    }

    /**
     * This function loads/creates a new XSD to validate an XML file
     * @return Returns a new Instance of Schema, that will be used to validate the XML file
     * @throws Exception before something goes ka-put, we go ka-boom
     */
    private Schema loadSchema() throws Exception{
        //Factoria de Schemas
        SchemaFactory schemaFactory = SchemaFactory.newInstance(XMLConstants.W3C_XML_SCHEMA_NS_URI);
        //Schema de validacion
        return schemaFactory.newSchema(new File(xsdURL));
    }

    /**
     * This function takes care of parsing all the info fom a Document and loads it onto a new Configuration Instance
     * @param document Document where the config is stored
     * @return A new Configuration instance with all the info form Document
     */
    private Configuration parseFromDocument(Document document) {
        //Leer el objeto document creado y crear el objeto Configuration
        int httpPort = Integer.parseInt(document.getElementsByTagName("http").item(0).getTextContent());
        int numClients = Integer.parseInt(document.getElementsByTagName("numClients").item(0).getTextContent());
        String webServiceURL = document.getElementsByTagName("webservice").item(0).getTextContent();
        String dbUser = document.getElementsByTagName("user").item(0).getTextContent();
        String dbPassword = document.getElementsByTagName("password").item(0).getTextContent();
        String dbURL = document.getElementsByTagName("url").item(0).getTextContent();

        List<ServerConfiguration> servers = new ArrayList<>();
        NodeList serverNodes = document.getElementsByTagName("server");
        for (int i = 0; i < serverNodes.getLength(); i++) {
            Element serverNode = (Element) serverNodes.item(i);
            String name = serverNode.getAttribute("name");
            String wsdl = serverNode.getAttribute("wsdl");
            String namespace = serverNode.getAttribute("namespace");
            String service = serverNode.getAttribute("service");
            String httpAddress = serverNode.getAttribute("httpAddress");

            servers.add(new ServerConfiguration(name, wsdl, namespace, service, httpAddress));
        }

        //Construir la configuration
        return new Configuration(httpPort, numClients, webServiceURL,
                dbUser, dbPassword, dbURL, servers);
    }

    /**
     * This function takes care of loading the XML file using SAX
     * @param reader The reader that has the XML info
     * @return Returns a Configuration instance with all the info provided by the input reader
     * @throws Exception before something goes ka-put, we go ka-boom
     */
    private Configuration loadWithSAX(Reader reader) throws Exception {
        return null;
    }

}
