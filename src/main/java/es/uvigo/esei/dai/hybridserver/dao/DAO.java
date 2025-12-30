package es.uvigo.esei.dai.hybridserver.dao;

import es.uvigo.esei.dai.hybridserver.PageNotFoundException;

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
    String create(String contenido);

    /**
     * Deletes a page from the DAO
     *
     * @param id uuid of the page we want to delete
     * @throws PageNotFoundException in case something goes wrong (it goes boom, but no harm on the database)
     */
    void delete(String id) throws PageNotFoundException;

    /**
     * Returns the contents of a page by the given uuid
     *
     * @param id The uuid of the page we want to retrieve
     * @return Returns the contents of the page
     * @throws PageNotFoundException in case something goes wrong (it goes boom, but no harm on the database)
     */
    String get(String id) throws PageNotFoundException;

    /**
     * Generated a list with all the available pages
     *
     * @return Returns a list with all the available pages to look for
     */
    List<String> listUUID();

    /**
     * Creates a new uuid for a new entry
     *
     * @return Returns the newly generated uuid
     */
    String createUUID();
}
