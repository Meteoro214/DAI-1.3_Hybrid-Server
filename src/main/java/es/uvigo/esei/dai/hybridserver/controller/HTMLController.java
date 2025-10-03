package es.uvigo.esei.dai.hybridserver.controller;

import es.uvigo.esei.dai.hybridserver.dao.HTMLDAO;
import es.uvigo.esei.dai.hybridserver.dao.MapHTMLDAO;

import java.util.Map;

public class HTMLController extends ResourceController {

    public HTMLController(String url,String user,String pass) {
        //super.dao = dao;
    }

    public HTMLController(Map<String, String> pages) {
        super.dao = new MapHTMLDAO(pages);
    }

}
