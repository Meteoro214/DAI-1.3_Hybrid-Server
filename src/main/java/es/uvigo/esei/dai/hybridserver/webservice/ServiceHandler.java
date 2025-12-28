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
     * TODO OC
     *
     * @param resource
     * @param id
     * @return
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
                } catch (InternalServerErrorException e) {
                    toRet = null;
                }
                if (toRet != null) break;
            }
        }
        return toRet;
    }

    /**
     * TODO DOC
     *
     * @param hss
     * @param resource
     * @param id
     * @return
     */
    private String serviceGet(HybridServerService hss, String resource, String id) throws InternalServerErrorException {
        String toRet;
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
     * TODO DOC
     *
     * @param resource
     * @return
     */
    public Map<String, List<String>> list(String resource) {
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
     * TODO DOC
     *
     * @param resource
     * @param hss
     * @param address
     * @return
     */
    private List<String> listWithLink(String resource, HybridServerService hss, String address) {
        List<String> toRet = new ArrayList<>();
        List<String> uuids = this.serviceList(resource,hss);
        for (String uuid : uuids) {
            toRet.add(crearHiperLink(address, resource, uuid));
        }
        return toRet;
    }

    /**
     * TODO DOC
     * @param resource
     * @param hss
     * @return
     */
    private List<String> serviceList(String resource, HybridServerService hss) {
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