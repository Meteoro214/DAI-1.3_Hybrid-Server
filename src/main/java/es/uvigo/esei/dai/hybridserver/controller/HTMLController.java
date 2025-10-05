package es.uvigo.esei.dai.hybridserver.controller;

import es.uvigo.esei.dai.hybridserver.dao.DBHTMLDAO;
import es.uvigo.esei.dai.hybridserver.dao.MapHTMLDAO;
import java.util.Map;

/**
 * Created.
 * Class that implements a controller for HTML resources.
 */
public class HTMLController extends ResourceController {

    public HTMLController(String url,String user,String pass) {
        super.dao = new DBHTMLDAO(url,user,pass);
    }

    public HTMLController(Map<String, String> pages) {
        super.dao = new MapHTMLDAO(pages);
    }

}
