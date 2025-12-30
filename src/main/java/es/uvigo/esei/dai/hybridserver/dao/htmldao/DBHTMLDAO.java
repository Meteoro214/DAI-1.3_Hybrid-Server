package es.uvigo.esei.dai.hybridserver.dao.htmldao;

import es.uvigo.esei.dai.hybridserver.dao.DBResourceDAO;

/**
 * Created.
 * Class that represents an HTMLDAO that works with databases.
 */
public class DBHTMLDAO extends DBResourceDAO implements HTMLDAO {

    public DBHTMLDAO(String url, String user, String pass) {
        super(url, user, pass, "HTML");
    }

}