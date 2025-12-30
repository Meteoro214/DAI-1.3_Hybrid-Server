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

import es.uvigo.esei.dai.hybridserver.parsing.ParsingUtils;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import java.io.Reader;
import java.util.ArrayList;
import java.util.List;

/**
 * This class takes care of converting the Configuration XML into a Configuration instance so we can load the server with said config.
 */
public class XMLConfigurationLoader {

    //Decide si usa DOM o SAX para validar XML
    private final static boolean useSAX = true;
    private final String xsdURL = "configuration.xsd";

    /**
     * This function creates an instance of Configuration with the info provided by the reader (XML file)
     *
     * @param reader The reader that has the XML info
     * @return Returns a Configuration instance with all the info provided by the input reader
     * @throws Exception before something goes ka-put we go ka-boom (if validation fails)
     */
    public Configuration load(Reader reader) throws Exception {
        return this.loadConf(reader);
    }

    /**
     * This function takes care of parsing the info from the XML (contained on the reader) and turning it into a Configuration instance
     * @param reader The reader that has the XML info
     * @return Returns a Configuration instance with all the info provided by the input reader
     * @throws Exception before something goes ka-put we go ka-boom (if validation fails)
     */
    private Configuration loadConf(Reader reader) throws Exception {
        if(useSAX){
            //Using SAX
            return this.loadWithSAX(reader);
        }
        else{
            //Using DOM
            return this.loadWithDOM(reader);
        }
    }

    /**
     * This function takes care of loading the XML file using SAX
     * @param reader The reader that has the XML info
     * @return Returns a Configuration instance with all the info provided by the input reader
     * @throws Exception before something goes ka-put, we go ka-boom (if validation fails)
     */
    private Configuration loadWithSAX(Reader reader) throws Exception {
        return ParsingUtils.loadAndValidateSAX(reader,xsdURL);
    }

    /**
     * This function takes care of loading the XML file using DOM
     * @param reader The reader that has the XML info
     * @return Returns a Configuration instance with all the info provided by the input reader
     * @throws Exception before something goes ka-put, we go ka-boom (if validation fails)
     */
    private Configuration loadWithDOM(Reader reader) throws Exception {
        return parseFromDocument(ParsingUtils.loadAndValidateDOM(reader,xsdURL));
    }

    /**
     * This function takes care of parsing all the info fom a DOM Document and loads it onto a new Configuration Instance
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

}
