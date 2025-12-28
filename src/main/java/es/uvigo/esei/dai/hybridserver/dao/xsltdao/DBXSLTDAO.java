package es.uvigo.esei.dai.hybridserver.dao.xsltdao;

import es.uvigo.esei.dai.hybridserver.dao.DBResourceDAO;
import es.uvigo.esei.dai.hybridserver.dao.PageNotFoundException;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Created.
 * Class that represents an XSLTDAO that works with databases.
 */
public class DBXSLTDAO extends DBResourceDAO implements XSLTDAO {

    public DBXSLTDAO(String url, String user, String pass) {
        super(url, user, pass,"XSLT");
    }

    /**
     * Creates a new entry for the server's database.
     * NOTE : It creates an XSLT with no XSD, must be updated with updateXSD() if this method is used
     *
     * @param contenido the XSLT
     * @return the assigned ID
     * @throws RuntimeException If something goes wrong before it goes kaput we go kaboom
     */
    @Override
    public String create(String contenido) throws RuntimeException {
        String uuid;
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD)) {
            try (PreparedStatement statement = conn.prepareStatement("INSERT INTO XSLT" +
                    "(uuid ,content,xsd) VALUES (?,?,null)")) {

                uuid = this.createUUID();
                statement.setString(1, uuid);
                statement.setString(2, contenido);
                int res = statement.executeUpdate();
                //Retorna el número de filas afectadas
                if (res != 1) throw new SQLException();
            }
        } catch (SQLException e) {
            throw new RuntimeException();
        }
        return uuid;
    }

    /**
     * Updates the XSD for a given XSLT
     *
     * @param uuid the uuid of the XSL to update
     * @param xsd  the xsd uuid to add
     * @throws PageNotFoundException in case something goes wrong (it goes boom, but no harm on the database)
     */
    @Override
    public void updateXSD(String uuid, String xsd) throws PageNotFoundException, RuntimeException {
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD)) {
            try (PreparedStatement statement = conn.prepareStatement("UPDATE XSLT SET xsd = ? WHERE uuid=?")) {
                statement.setString(1, xsd);
                statement.setString(2, uuid);
                int res = statement.executeUpdate();
                //Retorna el número de filas afectadas
                if (res != 1) throw new PageNotFoundException();
            }
        } catch (SQLException e) {
            throw new RuntimeException();
        }
    }

    /**
     * Returns the XSD of a page by the given uuid
     *
     * @param id The uuid of the page we want to retrieve
     * @return Returns the XSD of the page
     * @throws PageNotFoundException in case something goes wrong (it goes boom, but no harm on the database)
     */
    @Override
    public String getXSD(String id) throws PageNotFoundException, RuntimeException {
        String xsd;
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD)) {
            try (PreparedStatement statement = conn.prepareStatement("SELECT xsd FROM XSLT WHERE uuid = ?")) {
                // Hacer sets en base a cómo se organiza la base de datos
                statement.setString(1, id);
                try (ResultSet res = statement.executeQuery()) {
                    if (res.next()) { //Equivalente a la vez a hasNext y next, es un iterator
                        xsd = res.getString("xsd");
                    } else { //No ha encontrado paginas
                        throw new PageNotFoundException();
                    }
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException();
        }
        return xsd;
    }

    /**
     * Creates a new entry for the server's database.
     *
     * @param contenido the XSLT
     * @param xsd       the xsd
     * @return the assigned ID
     * @throws RuntimeException If something goes wrong before it goes kaput we go kaboom
     */
    @Override
    public String create(String contenido, String xsd) {
        String uuid;
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD)) {
            try (PreparedStatement statement = conn.prepareStatement("INSERT INTO XSLT" +
                    "(uuid ,content,xsd) VALUES (?,?,?)")) {

                uuid = this.createUUID();
                statement.setString(1, uuid);
                statement.setString(2, contenido);
                statement.setString(3, xsd);
                int res = statement.executeUpdate();
                //Retorna el número de filas afectadas
                if (res != 1) throw new SQLException();
            }
        } catch (SQLException e) {
            throw new RuntimeException();
        }
        return uuid;
    }

}