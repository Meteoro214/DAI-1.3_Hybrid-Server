package es.uvigo.esei.dai.hybridserver.webservice;

import es.uvigo.esei.dai.hybridserver.ServerConfiguration;
import jakarta.xml.ws.Service;
import jakarta.xml.ws.WebServiceException;

import javax.xml.namespace.QName;
import java.net.MalformedURLException;
import java.net.URL;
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


//Si la base de datos remota da un 500 se puede ignorar
    //Si la local falla y da un 500 se comprueba igual en las otras y se da 404 o el que toque
    //500 se van a la mierda

    //los get recorren todos los servicios
    //los list les llega 1 servicio concreto por nombre
    //los listAll devuelven el mapa de nombres



    //si peta algun service no pasa nada

    /**
     *  TODO
     * @param uuid
     * @return
     */
    public String getHTML(String uuid) {
        //null si no existe, el recurso si existe, sin errores si peta?
    }

    /**
     * TODO
     * @param uuid
     * @return
     */
    public String getXML(String uuid) {
        //null si no existe, el recurso si existe, sin errores si peta?
    }

    /**
     * TODO
     * @param uuid
     * @return
     */
    public String getXSD(String uuid) {
        //null si no existe, el recurso si existe, sin errores si peta?
    }

    /**
     * TODO
     * @param uuid
     * @return
     */
    public String getXSLT(String uuid) {
        //null si no existe, el recurso si existe, sin errores si peta?
    }

    /**
     * TODO
     * @param serviceName
     * @return
     */
    public List<String> listHTML(String serviceName) {
        //la lista con lo que tenga, que hacer si falla?
        //gestionar los hiperlinks y los nombres
    }

    /**
     * TODO
     * @param serviceName
     * @return
     */
    public List<String> listXML(String serviceName) {
        //la lista con lo que tenga, que hacer si falla?
        //gestionar los hiperlinks y los nombres
    }

    /**
     * TODO
     * @param serviceName
     * @return
     */
    public List<String> listXSD(String serviceName) {
        //la lista con lo que tenga, que hacer si falla?
        //gestionar los hiperlinks y los nombres
    }

    /**
     * TODO
     * @param serviceName
     * @return
     */
    public List<String> listXSLT(String serviceName) {
        //la lista con lo que tenga, que hacer si falla?
        //gestionar los hiperlinks y los nombres
    }

    /**
     * TODO
     * @return
     */
    public Map<String,List<String>> listAllHTML(){
        //devuelve un mapa asociando nombre de servidor y sus recursos, o un mensaje si hay un error, o vacio/mensaje si no hay recursos
    }

    /**
     * TODO
     * @return
     */
    public Map<String,List<String>> listAllXML(){
        //devuelve un mapa asociando nombre de servidor y sus recursos, o un mensaje si hay un error, o vacio/mensaje si no hay recursos
    }

    /**
     * TODO
     * @return
     */
    public Map<String,List<String>> listAllHTML(){
        //devuelve un mapa asociando nombre de servidor y sus recursos, o un mensaje si hay un error, o vacio/mensaje si no hay recursos
    }

    /**
     * TODO
     * @return
     */
    public Map<String,List<String>> listAllHTML(){
        //devuelve un mapa asociando nombre de servidor y sus recursos, o un mensaje si hay un error, o vacio/mensaje si no hay recursos
    }

    /**
     * TODO
     * @param serviceName
     * @return
     */
    public String getAddress(String serviceName){
        //retorna el httpaddress del servicio concreto
    }

    /**
     * TODO
     * @param id
     * @return
     */
    public String getXSDIdByXSLT(String id) {
        //null si no existe el XSD, el recuros si existe, errores como?
        //Si no existe el XSLT no pasa nada?
    }


    /**
     * TODO
     * @param pos
     * @return
     */
    private HybridServerService getService(int pos) {
        ServerConfiguration conf = servers.get(pos);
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


    //Tal vez el acceso a los controladores o a los dao hacerlo directamente en esta clase?
    //mejor no pero pensarlo
}
