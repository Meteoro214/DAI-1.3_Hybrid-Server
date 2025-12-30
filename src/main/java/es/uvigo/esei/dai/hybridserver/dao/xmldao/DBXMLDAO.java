package es.uvigo.esei.dai.hybridserver.dao.xmldao;

import es.uvigo.esei.dai.hybridserver.dao.DBResourceDAO;

/**
 * Created.
 * Class that represents an XMLDAO that works with databases.
 */
public class DBXMLDAO extends DBResourceDAO implements XMLDAO {

    public DBXMLDAO(String url, String user, String pass) {
        super(url, user, pass,"XML");
    }

}