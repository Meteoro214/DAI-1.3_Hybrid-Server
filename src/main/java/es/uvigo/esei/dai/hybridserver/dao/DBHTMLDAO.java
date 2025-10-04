package es.uvigo.esei.dai.hybridserver.dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * TODO
 * Created.
 * Class that represents an HTMLDAO that works with databases.
 */
class DBHTMLDAO implements HTMLDAO {

    private final Connection conn;

    public DBHTMLDAO(Connection con) {
        this.conn = con;
    }

    /**
     * Creates a new entry for the server's database
     * 
     * @throws SQLException in case something goes wrong during the insertion
     */ 
    @Override
    public String create(String contenido) {
        char[] uuid = new char[36];
        try (PreparedStatement statement = this.conn.prepareStatement("INSERT INTO HTTP" +
                "(uuid ,content) VALUES (?,?)")) {

            // Hacer sets en base a cómo se organiza la base de datos
            uuid = UUID.randomUUID().toString().toCharArray();
            statement.setString(1, uuid.toString());
            statement.setString(1, contenido);

            int result = statement.executeUpdate();
            if (result != -1) {
                throw new SQLException();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return uuid.toString();
    }

    /**
     * Deletes a new entry for the server's database
     * 
     * @throws SQLException if something goes wrong during the deletion
     * @throws PageNotFoundException in case the page you're trying to delete does no exists (nothing gets done on the database, no entries get harmed)
     */ 
    @Override
    public void delete(String id) throws PageNotFoundException {
        try (PreparedStatement statement = this.conn.prepareStatement("DELETE FROM HTTP WHERE id = ?")) {
            statement.setString(1, id);
            int res = statement.executeUpdate();
            if (res == -1) throw new PageNotFoundException();
        } catch (SQLException b) {
            b.printStackTrace();
        } catch(PageNotFoundException e){
            e.printStackTrace();
        }
    }
    
    /**
     * Gets the content of an entry 
     * 
     * @param id The uuid of the content we want to look for/obtain
     * 
     * @throws SQLException if something goes wrong during the Query
     * @throws PageNotFoundException in case the page you're trying to get something that does not exist (no entries get harmed)
     * 
     * @return Returns the content you were looking for
     */ 
    @Override
    public String get(String id) throws PageNotFoundException {
        String content = null;
        try (PreparedStatement statement = this.conn.prepareStatement("SELECT content FROM HTTP WHERE uuid = ?")) {

            // Hacer sets en base a cómo se organiza la base de datos
            statement.setString(1, id);

            ResultSet res = statement.executeQuery();
            if (res.wasNull())
                throw new PageNotFoundException();
            else {
                content = res.getString("content");
            }
        } catch (PageNotFoundException e) {
            e.printStackTrace();
        } catch (SQLException b) {
            b.printStackTrace();
        }
        return content;
    }

    /**
     * Gets all the contents from the database
     * 
     * @throws SQLException in case something goes wrong during the Query
     * 
     * @return Returns a List with all the contents stored on the database
     */ 
    @Override
    public List<String> list() {
        List<String> list = new ArrayList<>();
        try (PreparedStatement statement = this.conn.prepareStatement("SELECT * FROM HTTP")) {

            ResultSet res = statement.executeQuery();
            while (res.next()) {
                list.add(res.getString("content"));
            }
        } catch (SQLException b) {
            b.printStackTrace();
        }
        return list;
    }

}