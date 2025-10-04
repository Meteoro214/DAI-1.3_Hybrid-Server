package es.uvigo.esei.dai.hybridserver.dao;

import java.util.*;

/**
 * TODO document
 */
public class MapHTMLDAO implements HTMLDAO {

    private final Map<String, String> map;

    public MapHTMLDAO() {
        this(new HashMap<>());
    }

    public MapHTMLDAO(Map<String, String> map) {
        this.map = map;
    }

    @Override
    public String create(String contenido) {
        String id = createUUID();
        map.put(id, contenido);
        return id;
    }

    @Override
    public void delete(String id) throws PageNotFoundException {
        if (!map.containsKey(id)) {
            throw new PageNotFoundException();
        }
        map.remove(id);
    }

    @Override
    public String get(String id) throws PageNotFoundException {
        if (!map.containsKey(id)) {
            throw new PageNotFoundException();
        }
        return map.get(id);
    }

    @Override
    public List<String> listUUID() {
        return new ArrayList<>(map.keySet());
    }

    @Override
    public String createUUID() {
        return UUID.randomUUID().toString();
    }
}
