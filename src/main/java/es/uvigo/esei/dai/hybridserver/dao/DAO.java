package es.uvigo.esei.dai.hybridserver.dao;

import java.util.List;

/**
 * Created.
 * Interface that representa a Data Access Object.
 */
public interface DAO {

    /**
     * Returns the id of the new generated page
     *
     * @param contenido Contents of the page we are creating
     * @return Returns the uuid of the new page created
     */
    public String create(String contenido); // Debe asignárse el id generado

    /**
     * Deletes a page from the DAO
     *
     * @param id uuid of the page we want to delete
     * @throws PageNotFoundException in case something goes wrong (it goes boom, but no harm on the database)
     */
    public void delete(String id) throws PageNotFoundException;

    /**
     * Returns the contents of a page by the given uuid
     *
     * @param id The uuid of the page we want to retrieve
     * @return Returns the contents of the page
     * @throws PageNotFoundException in case something goes wrong (it goes boom, but no harm on the database)
     */
    public String get(String id) throws PageNotFoundException;

    /**
     * Generated a list with all the available pages
     *
     * @return Returns a list with all the available pages to look for
     */
    public List<String> listUUID();

    /**
     * Creates a new uuid for a new entry
     *
     * @return Returns the newly generated uuid
     */
    public String createUUID();
}
