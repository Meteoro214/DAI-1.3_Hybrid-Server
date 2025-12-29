package es.uvigo.esei.dai.hybridserver.parsing.sax;

import es.uvigo.esei.dai.hybridserver.Configuration;
import es.uvigo.esei.dai.hybridserver.ServerConfiguration;
import org.xml.sax.Attributes;
import org.xml.sax.SAXException;
import org.xml.sax.helpers.DefaultHandler;

import java.util.ArrayList;
import java.util.List;

/**
 * TODO DOC este hay que documentar mucho xd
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
    public Configuration getConfiguration() {
        return conf;
    }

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

    @Override
    public void endDocument() throws SAXException {
        this.conf = new Configuration(httpPort, numClients, webServiceURL,
                dbUser, dbPassword, dbURL, servers);
    }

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
