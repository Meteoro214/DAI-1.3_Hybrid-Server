package es.uvigo.esei.dai.hybridserver.webservice;

import es.uvigo.esei.dai.hybridserver.ServerConfiguration;
import jakarta.xml.ws.Service;
import jakarta.xml.ws.WebServiceException;

import javax.xml.namespace.QName;
import java.net.MalformedURLException;
import java.net.URL;
import java.util.List;

/**
 * TODO Implement & document
 */
public class ServiceHandler {
    private List<ServerConfiguration> servers;


    public ServiceHandler(List<ServerConfiguration> servers) {
        this.servers = servers;
    }


    private HybridServerService getService(int pos){
        ServerConfiguration conf = servers.get(pos);
        try {
            URL url = new URL(conf.getWsdl());
            QName name = new QName(conf.getNamespace(), conf.getService());

            Service service = Service.create(url, name);
            return service.getPort(HybridServerService.class);

        } catch (MalformedURLException | WebServiceException e) {
            return  null;
        }
    }



    //para el get list hacer aqui para sacar nombres, hacer algo si esta caido?
    //devolver un mapa con el nombre  y la lista?


    //Tal vez el acceso a los controladores o a los dao hacerlo directamente en esta clase?
    //mejor no pero pensarlo
}
