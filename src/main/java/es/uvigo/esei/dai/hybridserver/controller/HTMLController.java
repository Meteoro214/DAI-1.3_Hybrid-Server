package es.uvigo.esei.dai.hybridserver.controller;

import es.uvigo.esei.dai.hybridserver.dao.HTMLDAO;
import es.uvigo.esei.dai.hybridserver.dao.MapHTMLDAO;

import java.util.Map;

/**
 * TODO
 * Created.
 * Class that represents a controller for HTML resources.
 */
public class HTMLController extends ResourceController {

    public HTMLController(String url,String user,String pass) {
        //super.dao = dao;
    }

    public HTMLController(Map<String, String> pages) {
        super.dao = new MapHTMLDAO(pages);
    }

}
