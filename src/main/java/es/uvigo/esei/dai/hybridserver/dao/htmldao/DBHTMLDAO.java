package es.uvigo.esei.dai.hybridserver.dao.htmldao;

import es.uvigo.esei.dai.hybridserver.dao.DBResourceDAO;
import es.uvigo.esei.dai.hybridserver.dao.PageNotFoundException;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Created.
 * Class that represents an HTMLDAO that works with databases.
 */
public class DBHTMLDAO extends DBResourceDAO implements HTMLDAO {

    public DBHTMLDAO(String url, String user, String pass) {
        super(url, user, pass,"HTML");
    }

}