package es.uvigo.esei.dai.hybridserver.dao;

import java.util.List;

public interface DAO {

    /**
     * Returns the id
     *
     * @param contenido
     * @return
     */
    public String create(String contenido); // Debe asignárse el id generado

    public void delete(String id) throws PageNotFoundException;

    public String get(String id) throws PageNotFoundException;

    public List<String> list();

}
