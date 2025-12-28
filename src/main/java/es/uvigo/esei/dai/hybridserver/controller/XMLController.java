package es.uvigo.esei.dai.hybridserver.controller;

import es.uvigo.esei.dai.hybridserver.dao.xmldao.DBXMLDAO;
import es.uvigo.esei.dai.hybridserver.http.MIME;
import es.uvigo.esei.dai.hybridserver.webservice.ServiceHandler;

/**
 * Created.
 * Class that implements a controller for XML resources.
 */
public class XMLController extends ResourceController {

    private static final String DELETE_PAGE_START = "<!DOCTYPE html><html><head><meta charset='UTF-8'>" +
            "<title>DELETE</title></head><body>" +
            "<h3>Se ha borrado la pagina XML con ID: "; // + id
    private static final String POST_PAGE_START = "<!DOCTYPE html><html><head><meta charset='UTF-8'>" +
            "<title>POST</title></head><body>" +
            "<h3>Se ha creado la pagina XML con el siguiente ID: "; // + hiperenlace
    private static final String LIST_PAGE_START = "<!DOCTYPE html><html><head><meta charset='UTF-8'>" +
            "<title>GET List</title></head><body>" +
            "<h3>Paginas XML disponibles en los servidores:</h3>" +
            "<h1>Local Server</h1>" +
            "<h3>"; // +  crear la lista

    /**
     * This creates a new Instance of the database so we can later on connect to it
     *
     * @param url            url of where the database is located to
     * @param user           username to access the database
     * @param pass           password to access the database
     * @param serviceHandler the serviceHandler for webservices
     */
    public XMLController(String url, String user, String pass, ServiceHandler serviceHandler) {
        super(new DBXMLDAO(url, user, pass), serviceHandler, MIME.APPLICATION_XML, "xml"
                , DELETE_PAGE_START, POST_PAGE_START, LIST_PAGE_START);
    }

}