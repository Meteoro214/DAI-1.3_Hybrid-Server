package es.uvigo.esei.dai.hybridserver.dao;

import es.uvigo.esei.dai.hybridserver.PageNotFoundException;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * This class takes care of holding the logic for the different resources currently available
 * This will allow a major ease when it comes to adding more resources to our server
 */
abstract public class DBResourceDAO implements DAO {

    protected final String DB_URL;
    protected final String DB_USER;
    protected final String DB_PASSWORD;
    protected final String TABLE_NAME;

    protected DBResourceDAO(String url, String user, String pass, String tableName) {
        this.DB_URL = url;
        this.DB_USER = user;
        this.DB_PASSWORD = pass;
        this.TABLE_NAME = tableName;
    }

    /**
     * Returns the id of the new generated page
     *
     * @param contenido Contents of the page we are creating
     * @return Returns the uuid of the new page created
     */
    @Override
    public String create(String contenido) {
        String uuid;
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD)) {
            try (PreparedStatement statement = conn.prepareStatement("INSERT INTO " + TABLE_NAME +
                    "(uuid ,content) VALUES (?,?)")) {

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
     * Deletes a page from the DAO
     *
     * @param id uuid of the page we want to delete
     * @throws PageNotFoundException in case something goes wrong (it goes boom, but no harm on the database)
     */
    @Override
    public void delete(String id) throws PageNotFoundException {
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD)) {
            try (PreparedStatement statement = conn.prepareStatement("DELETE FROM " + TABLE_NAME + " WHERE uuid = ?")) {
                statement.setString(1, id);
                int res = statement.executeUpdate();
                //Retorna el número de filas afectadas
                if (res != 1) throw new PageNotFoundException();
            }
        } catch (SQLException e) {
            throw new RuntimeException();
        }
    }

    /**
     * Returns the contents of a page by the given uuid
     *
     * @param id The uuid of the page we want to retrieve
     * @return Returns the contents of the page
     * @throws PageNotFoundException in case something goes wrong (it goes boom, but no harm on the database)
     */
    @Override
    public String get(String id) throws PageNotFoundException {
        String content;
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD)) {
            try (PreparedStatement statement = conn.prepareStatement("SELECT content FROM " + TABLE_NAME + " WHERE uuid = ?")) {
                // Hacer sets en base a cómo se organiza la base de datos
                statement.setString(1, id);
                try (ResultSet res = statement.executeQuery()) {
                    if (res.next()) { //Equivalente a la vez a hasNext y next, es un iterator
                        content = res.getString("content");
                    } else { //No ha encontrado paginas
                        throw new PageNotFoundException();
                    }
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException();
        }
        return content;
    }

    /**
     * Generated a list with all the available pages
     *
     * @return Returns a list with all the available pages to look for
     */
    @Override
    public List<String> listUUID() {
        List<String> list = new ArrayList<>();
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD)) {
            try (PreparedStatement statement = conn.prepareStatement("SELECT * FROM " + TABLE_NAME)) {
                try (ResultSet res = statement.executeQuery()) {
                    while (res.next()) {
                        list.add(res.getString("uuid"));
                    }
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException();
        }
        return list;
    }

    /**
     * Creates a new uuid for a new entry
     *
     * @return Returns the newly generated uuid
     */
    @Override
    public String createUUID() {
        return UUID.randomUUID().toString();
    }

}