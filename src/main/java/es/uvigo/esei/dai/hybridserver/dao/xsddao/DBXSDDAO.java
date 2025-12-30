package es.uvigo.esei.dai.hybridserver.dao.xsddao;

import es.uvigo.esei.dai.hybridserver.dao.DBResourceDAO;

/**
 * Created.
 * Class that represents an XSDDAO that works with databases.
 */
public class DBXSDDAO extends DBResourceDAO implements XSDDAO {

    public DBXSDDAO(String url, String user, String pass) {
        super(url, user, pass,"XSD");
    }

}