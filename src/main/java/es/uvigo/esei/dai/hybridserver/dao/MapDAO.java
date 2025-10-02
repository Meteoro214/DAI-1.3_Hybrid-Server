package es.uvigo.esei.dai.hybridserver.dao;

import java.util.*;

public class MapDAO implements DAO {

    private Map<String, String> map;

    public MapDAO() {
        this(new HashMap<>());
    }

    public MapDAO(Map<String, String> map) {
        this.map = map;
    }

    @Override
    public String create(String contenido) {
        String id = UUID.randomUUID().toString();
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
    public List<String> list() {
        return new ArrayList<>(map.keySet());
    }
}
