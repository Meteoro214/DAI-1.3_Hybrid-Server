package es.uvigo.esei.dai.hybridserver.parsing.sax;

import es.uvigo.esei.dai.hybridserver.Configuration;
import es.uvigo.esei.dai.hybridserver.ServerConfiguration;
import org.xml.sax.Attributes;
import org.xml.sax.SAXException;
import org.xml.sax.helpers.DefaultHandler;

import java.util.ArrayList;
import java.util.List;

/**
 * This class takes care of everything related to the Configurations
 * This also adds extra functionalities to the {@link DefaultHandler} from SAX
 */
public class ConfigurationHandler extends DefaultHandler {

    private int httpPort;
    private int numClients;
    private String webServiceURL;
    private String dbUser;
    private String dbPassword;
    private String dbURL;
    private List<ServerConfiguration> servers;
    private Configuration conf;
    private String currentTag;
    private String currentContent;
    private ServerConfiguration currentServerConfig;

    //Gestionar nulls
    //webservice puede ser null

    /**
     * This function is a getter that gives you the current {@link Configuration} instance
     * @return Returns the current {@link Configuration} instance
     */
    public Configuration getConfiguration() {
        return conf;
    }

    /**
     * This function loads all the parameters to null or  null-like values to emulate an empty config doc
     * @throws SAXException Before it goes ka-put we go ka-boom
     */
    @Override
    public void startDocument() throws SAXException {
        this.conf = null;
        this.httpPort = -1;
        this.numClients = -1;
        this.dbUser = null;
        this.dbPassword = null;
        this.dbURL = null;
        this.webServiceURL = null;
        this.servers = new ArrayList<>();

        this.currentTag = "";
        this.currentContent = "";
    }

    /**
     * This function takes care of ending the "fake document" that we start in the startDocument function
     * @throws SAXException Before it goes ka-put we go ka-boom
     */
    @Override
    public void endDocument() throws SAXException {
        this.conf = new Configuration(httpPort, numClients, webServiceURL,
                dbUser, dbPassword, dbURL, servers);
    }

    /**
     * This function takes care of loading some of the elements into the {@link Configuration} instance
     * @param uri The Namespace URI, or the empty string if the
     *        element has no Namespace URI or if Namespace
     *        processing is not being performed.
     * @param localName The local name (without prefix), or the
     *        empty string if Namespace processing is not being
     *        performed.
     * @param qName The qualified name (with prefix), or the
     *        empty string if qualified names are not available.
     * @param attributes The attributes attached to the element.  If
     *        there are no attributes, it shall be an empty
     *        Attributes object.
     * @throws SAXException Before it goes ka-put we go ka-boom
     */
    @Override
    public void startElement(String uri, String localName, String qName, Attributes attributes) throws SAXException {
        switch (localName) {
            case "configuration":
            case "connections":
            case "http":
            case "webservice":
            case "numClients":
            case "database":
            case "user":
            case "password":
            case "url":
            case "servers":
                currentTag = localName;
                break;
            case "server":
                currentTag = localName;
                currentServerConfig = new ServerConfiguration(
                    attributes.getValue("name"),
                        attributes.getValue("wsdl"),
                        attributes.getValue("namespace"),
                        attributes.getValue("service"),
                        attributes.getValue("httpAddress")
                );
                break;
            default:
                throw new SAXException();
        }
    }

    /**
     * This function adds info to the end of the Element (Configuration Instance) we are working on
     * @param uri The Namespace URI, or the empty string if the
     *        element has no Namespace URI or if Namespace
     *        processing is not being performed.
     * @param localName The local name (without prefix), or the
     *        empty string if Namespace processing is not being
     *        performed.
     * @param qName The qualified name (with prefix), or the
     *        empty string if qualified names are not available.
     * @throws SAXException Before it goes ka-put we go ka-boom
     */
    @Override
    public void endElement(String uri, String localName, String qName) throws SAXException {
        try {
            switch (localName) {
                //Tags that contain other tags
                case "configuration":
                case "connections":
                case "database":
                case "servers":
                    break;
                case "http":
                    this.httpPort = Integer.parseInt(this.currentContent);
                    break;
                case "webservice":
                    this.webServiceURL = this.currentContent;
                    break;
                case "numClients":
                    this.numClients = Integer.parseInt(this.currentContent);
                    break;
                case "user":
                    this.dbUser = this.currentContent;
                    break;
                case "password":
                    this.dbPassword = this.currentContent;
                    break;
                case "url":
                    this.dbURL = this.currentContent;
                    break;
                case "server":
                    this.servers.add(this.currentServerConfig);
                    break;
                default:
                    throw new SAXException();
            }
            currentContent = "";
        } catch (Exception e) {
            throw new SAXException();
        }
    }

    /**
     * This function adds the current content to the URL section
     * @param ch The characters.
     * @param start The start position in the character array.
     * @param length The number of characters to use from the
     *               character array.
     * @throws SAXException Before it goes ka-put we go ka-boom
     */
    @Override
    public void characters(char[] ch, int start, int length) throws SAXException {
        switch (currentTag) {
            //Tags that contain other tags
            case "configuration":
            case "connections":
            case "database":
            case "servers":
                break;
            case "server": break;
            case "http":
            case "webservice":
            case "numClients":
            case "user":
            case "password":
            case "url":
                this.currentContent += new String(ch, start, length);
                break;
            default:
                throw new SAXException();
        }
    }

}
