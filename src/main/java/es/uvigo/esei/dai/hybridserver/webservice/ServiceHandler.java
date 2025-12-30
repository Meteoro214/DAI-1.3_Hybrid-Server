package es.uvigo.esei.dai.hybridserver.webservice;

import es.uvigo.esei.dai.hybridserver.ServerConfiguration;
import es.uvigo.esei.dai.hybridserver.InternalServerErrorException;
import es.uvigo.esei.dai.hybridserver.dao.PageNotFoundException;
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
 * This takes care of Handling everything related to the Services/Servers.
 */
public class ServiceHandler {

    private final List<ServerConfiguration> servers;

    public ServiceHandler(List<ServerConfiguration> servers) {
        this.servers = servers;
    }

    /**
     * This function gives you a [something] based on the provided resource and UUID
     *
     * @param resource The kind of resource you want to locate
     * @param id       The UUID of the resource you want to locate
     * @return Returns the [something] you were trying to look for or null if anything went wrong (Internal errors or not found)
     */
    public String get(String resource, String id) {
        String toRet = null;
        HybridServerService hss;
        for (ServerConfiguration server : servers) {
            //Si no se ha creado devuelve null
            hss = this.getService(server);
            if (hss != null) {
                try {
                    toRet = this.serviceGet(hss, resource, id);
                } catch (InternalServerErrorException ignored) {
                    //toRet remains null
                }
                if (toRet != null) break;
            }
        }
        return toRet;
    }

    /**
     * This function takes care of calling the corresponding getter based on the resource type and service/server we are in
     *
     * @param hss      The current Server/Service we are at or soliciting the resource from
     * @param resource The kind of resource we want to locate
     * @param id       The UUID of the resource we want to locate
     * @return Returns the [something] you were trying to look for or null of anything went wrong
     * @throws InternalServerErrorException Before it goes ka-put we go ka-boom
     */
    private String serviceGet(HybridServerService hss, String resource, String id) throws InternalServerErrorException {
        String toRet;
        try {
            switch (resource) {
                case "html":
                    toRet = hss.getHTML(id);
                    break;
                case "xml":
                    toRet = hss.getXML(id);
                    break;
                case "xsd":
                    toRet = hss.getXSD(id);
                    break;
                case "xslt":
                    toRet = hss.getXSLT(id);
                    break;
                default:
                    throw new InternalServerErrorException();
            }
        } catch (PageNotFoundException e) {
            toRet = null;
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
                } catch (InternalServerErrorException | PageNotFoundException ignored) {
                    //toRet remains null
                }
                if (toRet != null) break;
            }
        }
        return toRet;
    }

    /**
     * This function creates a list with all the available [elements] from a specified type for all the available servers
     * If a server is down, the list will be null
     *
     * @param resource Element type
     * @return A map with a list of elements from a specified resource per server/service available
     */
    public Map<String, List<String>> list(String resource) throws InternalServerErrorException {
        Map<String, List<String>> toRet = new HashMap<>();
        HybridServerService hss;
        for (ServerConfiguration server : servers) {
            //Si no se ha creado devuelve null
            hss = this.getService(server);
            String serverName = server.getName();
            if (hss != null) {
                toRet.put(serverName, this.listWithLink(resource, hss, server.getHttpAddress()));
            } else {
                toRet.put(serverName, null);
            }
        }
        return toRet;
    }

    /**
     * This function creates a list with all the available [elements] from a selected type and from a selected server/service
     *
     * @param resource The type of [element] we want to create the list for
     * @param hss      The server/service we want to create the list for
     * @param address  address to access the server/service
     * @return A list with the [elements] from service/server hyperlinked
     */
    private List<String> listWithLink(String resource, HybridServerService hss, String address) throws InternalServerErrorException {
        List<String> toRet = new ArrayList<>();
        List<String> uuids = this.serviceList(resource, hss);
        for (String uuid : uuids) {
            toRet.add(crearHiperLink(address, resource, uuid));
        }
        return toRet;
    }

    /**
     * This functions gives a list with all the elements from a said resource type from the current server/service
     *
     * @param resource The resource type we want to list the services to
     * @param hss      The service/server we want to list the elements from
     * @return Returns a list with all the available elements from a said type and from the provided server, or null if anything went wrong
     * @throws InternalServerErrorException Before it goes ka-put we go ka-boom
     */
    private List<String> serviceList(String resource, HybridServerService hss) throws InternalServerErrorException {
        String[] toRet;
        switch (resource) {
            case "html":
                toRet = hss.listHTML();
                break;
            case "xml":
                toRet = hss.listXML();
                break;
            case "xsd":
                toRet = hss.listXSD();
                break;
            case "xslt":
                toRet = hss.listXSLT();
                break;
            default:
                throw new InternalServerErrorException();
        }
        return List.of(toRet);
    }

    /**
     * This function takes care of creating the URL/Hyperlink for a specified file
     *
     * @param address  Location of the file
     * @param resource Name of the file/resource
     * @param id       UUID of the file/resource
     * @return Returns a formatted hyperlink that will allow you to access the resource
     */
    private String crearHiperLink(String address, String resource, String id) {
        return "<a href=\"" + address + resource + "?uuid=" + id + "\">" + id + "</a>";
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