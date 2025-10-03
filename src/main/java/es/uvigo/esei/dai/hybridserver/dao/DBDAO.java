package es.uvigo.esei.dai.hybridserver.dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

class DBDAO implements DAO {

    private final Connection conn;

    public DBDAO(Connection con) {
        this.conn = con;
    }

    @Override
    public String create(String contenido) {
        char[] uuid = new char[36];
        try (PreparedStatement statement = this.conn.prepareStatement("INSERT INTO HTML" +
                "(uuid ,content) VALUES (?,?)")) {

            // Hacer sets en base a cómo se organiza la base de datos
            uuid = UUID.randomUUID().toString().toCharArray();
            statement.setCharacterStream(0, null);
            ;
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

    @Override
    public void delete(String id) throws PageNotFoundException {
         try (PreparedStatement statement = this.conn.prepareStatement("DELETE * FROM HTTP WHERE id = ?")) {
            statement.setString(1, id);
            int res = statement.executeUpdate;
            if(res == -1) throw new PageNotFoundException();
        } catch (SQLException b) {
            b.printStackTrace();
        }
        return list;
    }
    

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

    @Override
    public List<String> list() {
        List<String> list = new ArrayList<>();
        try (PreparedStatement statement = this.conn.prepareStatement("SELECT * FROM HTTP")) {

            ResultSet res = statement.executeQuery();
            while(res.next()){
                list.add(res.getString("content"));
            }
        } catch (SQLException b) {
            b.printStackTrace();
        }
        return list;
    }

}