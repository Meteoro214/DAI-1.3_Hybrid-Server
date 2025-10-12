package es.uvigo.esei.dai.hybridserver.controller;

import es.uvigo.esei.dai.hybridserver.dao.DBHTMLDAO;
import es.uvigo.esei.dai.hybridserver.dao.MapHTMLDAO;

import java.util.List;
import java.util.Map;

/**
 * Created.
 * Class that implements a controller for HTML resources.
 * TODO Document
 */
public class HTMLController extends ResourceController {

    private static final String DEFAULT_PAGE = "<!DOCTYPE html><html><head><meta charset='UTF-8'>" +
            "<title>Bienvenida</title></head><body>" +
            "<h1>Hybrid Server</h1><br>" +
            "<h2>Grupo 1.3</h2><br>" +
            "<h3>Desarrollado por:<br>" +
            "Daniel Fabián Rodríguez Lorenzo<br>" +
            "Tatiana María Quintas Rodríguez<br>" +
            "<br><br><a href=\"/html\">Listado de Paginas</a>" +
            "</h3></body></html>";
    private static final String DELETE_PAGE_START = "<!DOCTYPE html><html><head><meta charset='UTF-8'>" +
            "<title>DELETE</title></head><body>" +
            "<h3>Se ha borrado la pagina con ID: "; // + id
    private static final String POST_PAGE_START = "<!DOCTYPE html><html><head><meta charset='UTF-8'>" +
            "<title>POST</title></head><body>" +
            "<h3>Se ha creado  la pagina con el siguiente ID: "; // + hiperenlace
    private static final String LIST_PAGE_START = "<!DOCTYPE html><html><head><meta charset='UTF-8'>" +
            "<title>GET List</title></head><body>" +
            "<h3>Paginas disponibles en el servidor:"; // +  crear la lista
    private static final String PAGE_ENDING = "</h3></body></html>";


    /**
     * @param url
     * @param user
     * @param pass
     */
    public HTMLController(String url, String user, String pass) {
        super.dao = new DBHTMLDAO(url, user, pass);
    }

    /**
     * @param pages
     */
    public HTMLController(Map<String, String> pages) {
        super.dao = new MapHTMLDAO(pages);
    }

    /**
     * @return
     */
    public String getDefaultPage() {
        return DEFAULT_PAGE;
    }

    /**
     * @param id
     * @return
     */
    public String getPostResponsePage(String id) {
        return POST_PAGE_START + crearHiperLink(id) + PAGE_ENDING;
    }


    /**
     * TODO doc
     *
     * @param id
     * @return
     */
    public String getDeleteResponsePage(String id) {
        return DELETE_PAGE_START + id + PAGE_ENDING;
    }

    public String GETListResponsePage() {
        StringBuilder sb = new StringBuilder("<br>");
        //Crear hiperlinks
        List<String> ids = super.list();
        for (String id : ids) {
            sb.append(this.crearHiperLink(id)).append("<br>");
        }
        return LIST_PAGE_START + sb.toString() + PAGE_ENDING;
    }

    /**
     * @param id
     * @return
     */
    private String crearHiperLink(String id) {
        return "<a href=\"html?uuid=" + id + "\">" + id + "</a>";

    }
}
