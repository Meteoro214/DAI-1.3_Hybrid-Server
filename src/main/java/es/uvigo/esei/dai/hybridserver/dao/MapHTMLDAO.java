package es.uvigo.esei.dai.hybridserver.dao;

import java.util.*;

/**
 * Created.
 * Class that represents an HTMLDAO that works with memory.
 */
public class MapHTMLDAO implements HTMLDAO {

    private final Map<String, String> map;

    public MapHTMLDAO() {
        this(new HashMap<>());
    }

    public MapHTMLDAO(Map<String, String> map) {
        this.map = map;
    }

    /**
     * Creates a new entry for the server's database.
     *
     * @param contenido the HTML page
     * @return the assigned ID
     */
    @Override
    public String create(String contenido) {
        String id = createUUID();
        map.put(id, contenido);
        return id;
    }

    /**
     * Deletes a new entry for the server's database.
     *
     * @throws PageNotFoundException in case the page you're trying to delete does not exist (nothing gets done on the database, no entries get harmed)
     */
    @Override
    public void delete(String id) throws PageNotFoundException {
        if (!map.containsKey(id)) {
            throw new PageNotFoundException();
        }
        map.remove(id);
    }

    /**
     * Gets the content of an entry
     *
     * @param id The uuid of the content we want to look for/obtain
     * @return Returns the content you were looking for.
     * @throws PageNotFoundException in case the page you're trying to get something that does not exist (no entries get harmed)
     */
    @Override
    public String get(String id) throws PageNotFoundException {
        if (!map.containsKey(id)) {
            throw new PageNotFoundException();
        }
        return map.get(id);
    }

    /**
     * Gets all the UUIDs from the database
     *
     * @return Returns a List with all the contents stored on the database
     */
    @Override
    public List<String> listUUID() {
        return new ArrayList<>(map.keySet());
    }

    /**
     * Creates the ID for the database (UUID)
     *
     * @return the ID as a String
     */
    @Override
    public String createUUID() {
        return UUID.randomUUID().toString();
    }
}
