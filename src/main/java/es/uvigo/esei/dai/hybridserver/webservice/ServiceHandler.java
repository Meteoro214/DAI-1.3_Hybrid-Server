package es.uvigo.esei.dai.hybridserver.webservice;

import es.uvigo.esei.dai.hybridserver.ServerConfiguration;
import es.uvigo.esei.dai.hybridserver.controller.InternalServerErrorException;
import jakarta.xml.ws.Service;
import jakarta.xml.ws.WebServiceException;

import javax.xml.namespace.QName;
import java.net.MalformedURLException;
import java.net.URL;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * TODO Implement & document
 */
public class ServiceHandler {

    private List<ServerConfiguration> servers;

    public ServiceHandler(List<ServerConfiguration> servers) {
        this.servers = servers;
    }

    /**
     * This function returns the HTML content from a specified webService, using the corresponding HTML's uuid
     *
     * @param uuid ID of the
     * @return The HTML associated to the corresponding uuid or null if it does not exist
     * @throws InternalServerErrorException before it goes ka-put we go ka-boom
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
     * @throws InternalServerErrorException before it goes ka-put we go ka-boom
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
     * @throws InternalServerErrorException before it goes ka-put we go ka-boom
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
     * @throws InternalServerErrorException before it goes ka-put we go ka-boom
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
     * TODO
     *
     * @param id
     * @return The XSD's id from the specified id
     * @throws InternalServerErrorException before it goes ka-put we go ka-boom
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
     * TODO
     *
     * @return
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
        //La lista tiene todos los nombres de servidores registrados
        //si esta caido asocia null al nombre
        //si no esta caido asocia la lista preparada con hiperlinks

        //devuelve un mapa asociando nombre de servidor y sus recursos, o un mensaje si hay un error, o vacio/mensaje si no hay recursos
    }

    /**
     * TODO
     *
     * @return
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
     * TODO
     *
     * @return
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
     * TODO
     *
     * @return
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
     * TODO
     *
     * @return
     */
    private List<String> listHTMLWithLink(HybridServerService hss, String address) {
        //Leer del service y meterle a todos el hiperlink, consultar el otro
    }

    /**
     * TODO
     *
     * @return
     */
    private List<String> listXMLWithLink(HybridServerService hss, String address) {
        return null;
    }

    /**
     * TODO
     *
     * @return
     */
    private List<String> listXSDWithLink(HybridServerService hss, String address) {
        return null;
    }

    /**
     * TODO
     *
     * @return
     */
    private List<String> listXSLTWithLink(HybridServerService hss, String address) {
        return null;
    }

    /**
     * TODO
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


    //para el get list hacer aqui para sacar nombres, hacer algo si esta caido?
    //devolver un mapa con el nombre  y la lista?


//la list de 1 server dejarlo privado y que devuelva la lista preparada
    //la list que incluya el hiperlink construido, seria el map con el nombre y los hiperlinks

    //metodo de construir hiperlink
}
