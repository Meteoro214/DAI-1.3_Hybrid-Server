package es.uvigo.esei.dai.hybridserver.controller;

import es.uvigo.esei.dai.hybridserver.dao.DAO;
import es.uvigo.esei.dai.hybridserver.dao.PageNotFoundException;

import java.util.List;

/**
 * TODO
 */
public abstract class ResourceController {
    protected DAO dao;

    public String POST(String contenido) throws RuntimeException{
        return this.dao.create(contenido);
    }

    public void DELETE(String id) throws PageNotFoundException, RuntimeException{
        this.dao.delete(id);
    }

    public String GET(String id) throws PageNotFoundException, RuntimeException{
        return this.dao.get(id);
    }


    public List<String> list()  throws RuntimeException{
        return this.dao.listUUID();
    }

}

//Plantear como hacer controller
//procesar directamente en controller todo?


//Manejar el http en el clientmanager el resto en el controller?