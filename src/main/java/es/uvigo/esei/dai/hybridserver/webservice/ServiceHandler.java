package es.uvigo.esei.dai.hybridserver.webservice;

import es.uvigo.esei.dai.hybridserver.ServerConfiguration;
import es.uvigo.esei.dai.hybridserver.controller.InternalServerErrorException;
import jakarta.xml.ws.Service;
import jakarta.xml.ws.WebServiceException;

import javax.xml.namespace.QName;
import java.net.MalformedURLException;
import java.net.URL;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * TODO Implement & correct current docuemntation if needed
 */
public class ServiceHandler {

    private final List<ServerConfiguration> servers;

    public ServiceHandler(List<ServerConfiguration> servers) {
        this.servers = servers;
    }

    /**
     * This function returns the HTML content from a specified webService, using the corresponding HTML's uuid
     *
     * @param uuid ID of the
     * @return The HTML associated to the corresponding uuid or null if it does not exist
     */
    public String getHTML(String uuid) {
        String toRet = null;
        HybridServerService hss;
        for (ServerConfiguration server : servers) {
            //Si no se ha creado devuelve null
            hss = this.getService(server);
            if (hss != null) {
                try {
                    toRet = hss.getHTML(uuid);
                } catch (InternalServerErrorException e) {
                    toRet = null;
                }
                if (toRet != null) break;
            }
        }
        return toRet;
    }

    /**
     * This function gives you the XML content from a specified webService, using the corresponding XML's uuid
     *
     * @param uuid the XML's uuid
     * @return Returns the XML or null if it does not exist
     */
    public String getXML(String uuid) {
        String toRet = null;
        HybridServerService hss;
        for (ServerConfiguration server : servers) {
            //Si no se ha creado devuelve null
            hss = this.getService(server);
            if (hss != null) {
                try {
                    toRet = hss.getXML(uuid);
                } catch (InternalServerErrorException e) {
                    toRet = null;
                }
                if (toRet != null) break;
            }
        }
        return toRet;
    }

    /**
     * This function gives you the XSD content from a specified webService, using the corresponding XSD's uuid
     *
     * @param uuid The XSD's uuid
     * @return Returns the XSD or null if it does not exist
     */
    public String getXSD(String uuid) {
        String toRet = null;
        HybridServerService hss;
        for (ServerConfiguration server : servers) {
            //Si no se ha creado devuelve null
            hss = this.getService(server);
            if (hss != null) {
                try {
                    toRet = hss.getXSD(uuid);
                } catch (InternalServerErrorException e) {
                    toRet = null;
                }
                if (toRet != null) break;
            }
        }
        return toRet;
    }

    /**
     * This function gives you the XSLT content from a specified webService, using the corresponding XSLT's uuid
     *
     * @param uuid The XSLT's uuid
     * @return Returns the XSLT or null if it does not exist
     */
    public String getXSLT(String uuid) {
        String toRet = null;
        HybridServerService hss;
        for (ServerConfiguration server : servers) {
            //Si no se ha creado devuelve null
            hss = this.getService(server);
            if (hss != null) {
                try {
                    toRet = hss.getXSLT(uuid);
                } catch (InternalServerErrorException e) {
                    toRet = null;
                }
                if (toRet != null) break;
            }
        }
        return toRet;
    }

    /**
     * This function gives the XSD's id associated to the provided XSLT's id
     *
     * @param id The XSLT's id
     * @return The XSD's id from the specified id
     */
    public String getXSDIdByXSLT(String id) {
        String toRet = null;
        HybridServerService hss;
        for (ServerConfiguration server : servers) {
            //Si no se ha creado devuelve null
            hss = this.getService(server);
            if (hss != null) {
                try {
                    toRet = hss.getXSDIdByXSLT(id);
                } catch (InternalServerErrorException e) {
                    toRet = null;
                }
                if (toRet != null) break;
            }
        }
        return toRet;
    }

    /**
     * This function gives you a list with all the HTML links from each available server
     * If a server is down the list of links will be null.
     *
     * @return A Map (server, HTMLs) containing a list with all the HTMLs available on each server
     */
    public Map<String, List<String>> listHTML() {
        Map<String, List<String>> toRet = new HashMap<>();
        HybridServerService hss;
        for (ServerConfiguration server : servers) {
            //Si no se ha creado devuelve null
            hss = this.getService(server);
            String serverName = server.getName();
            if (hss != null) {
                toRet.put(serverName, this.listHTMLWithLink(hss, server.getHttpAddress()));
            } else {
                toRet.put(serverName, null);
            }
        }
        return toRet;
    }

    /**
     * This function gives you a list with all the available XML files for every available server
     * If a server is down the list of links will be null.
     *
     * @return A Map (server, XMLs) containing a list with all the XMLs available on each server
     */
    public Map<String, List<String>> listXML() {
        Map<String, List<String>> toRet = new HashMap<>();
        HybridServerService hss;
        for (ServerConfiguration server : servers) {
            //Si no se ha creado devuelve null
            hss = this.getService(server);
            String serverName = server.getName();
            if (hss != null) {
                toRet.put(serverName, this.listXMLWithLink(hss, server.getHttpAddress()));
            } else {
                toRet.put(serverName, null);
            }
        }
        return toRet;
    }

    /**
     * This function gives you a list with all the available XSD files for every available server
     * If a server is down the list of links will be null.
     *
     * @return A Map (server, XSDs) containing a list with all the XSDs available on each server
     */
    public Map<String, List<String>> listXSD() {
        Map<String, List<String>> toRet = new HashMap<>();
        HybridServerService hss;
        for (ServerConfiguration server : servers) {
            //Si no se ha creado devuelve null
            hss = this.getService(server);
            String serverName = server.getName();
            if (hss != null) {
                toRet.put(serverName, this.listXSDWithLink(hss, server.getHttpAddress()));
            } else {
                toRet.put(serverName, null);
            }
        }
        return toRet;
    }

    /**
     * This function gives you a list with all the available XSLT files for every available server
     * If a server is down the list of links will be null.
     *
     * @return A Map (server, XSLTs) containing a list with all the XSLTs available on each server
     */
    public Map<String, List<String>> listXSLT() {
        Map<String, List<String>> toRet = new HashMap<>();
        HybridServerService hss;
        for (ServerConfiguration server : servers) {
            //Si no se ha creado devuelve null
            hss = this.getService(server);
            String serverName = server.getName();
            if (hss != null) {
                toRet.put(serverName, this.listXSLTWithLink(hss, server.getHttpAddress()));
            } else {
                toRet.put(serverName, null);
            }
        }
        return toRet;
    }

    /**
     * This function gives you a list with all the HTMLs available and linked from an specified server
     *
     * @param hss     The specified Service to get the list from
     * @param address Idk yet
     * @return A list with all the HTML pages hyperlinked
     */
    private List<String> listHTMLWithLink(HybridServerService hss, String address) {
        List<String> toRet = new ArrayList<>();
        List<String> uuids = hss.listHTML();
        for (String uuid : uuids) {
            toRet.add(crearHiperLink(address, "html", uuid));
        }
        return toRet;
    }

    /**
     * This function gives you a list with all the XMLs available and linked from an specified server
     *
     * @param hss     The specified Service to get the list from
     * @param address Idk yet
     * @return A list with all the XML pages hyperlinked
     */
    private List<String> listXMLWithLink(HybridServerService hss, String address) {
        List<String> toRet = new ArrayList<>();
        List<String> uuids = hss.listXML();
        for (String uuid : uuids) {
            toRet.add(crearHiperLink(address, "xml", uuid));
        }
        return toRet;
    }

    /**
     * This function gives you a list with all the XSDs available and linked from an specified server
     *
     * @param hss     The specified Service to get the list from
     * @param address Idk yet
     * @return A list with all the XSDs pages hyperlinked
     */
    private List<String> listXSDWithLink(HybridServerService hss, String address) {
        List<String> toRet = new ArrayList<>();
        List<String> uuids = hss.listXSD();
        for (String uuid : uuids) {
            toRet.add(crearHiperLink(address, "xsd", uuid));
        }
        return toRet;
    }

    /**
     * This function gives you a list with all the XSLTs available and linked from an specified server
     *
     * @param hss     The specified Service to get the list from
     * @param address Idk yet
     * @return A list with all the XSLT pages hyperlinked
     */
    private List<String> listXSLTWithLink(HybridServerService hss, String address) {
        List<String> toRet = new ArrayList<>();
        List<String> uuids = hss.listXSLT();
        for (String uuid : uuids) {
            toRet.add(crearHiperLink(address, "xslt", uuid));
        }
        return toRet;
    }

    /**
     * This function takes care of creating the URL/Hyperlink for an specified file
     *
     * @param address  Location of the file
     * @param resource Name of the file/resource
     * @param id       UUID of the file/resource
     * @return Returns a formatted hyperlink that will allow you to access the resource
     */
    private String crearHiperLink(String address, String resource, String id) {
        return "<a href=" + address + resource + "?uuid=" + id + "\">" + id + "</a>";
    }

    /**
     * This function gives you a service based on the server's config
     *
     * @return It returns the specified service or null if it can't find it
     */
    private HybridServerService getService(ServerConfiguration conf) {
        try {
            URL url = new URL(conf.getWsdl());
            QName name = new QName(conf.getNamespace(), conf.getService());

            Service service = Service.create(url, name);
            return service.getPort(HybridServerService.class);

        } catch (MalformedURLException | WebServiceException e) {
            return null;
        }
    }

}
