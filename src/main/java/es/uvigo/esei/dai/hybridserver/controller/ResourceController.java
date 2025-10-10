package es.uvigo.esei.dai.hybridserver.controller;

import es.uvigo.esei.dai.hybridserver.dao.DAO;
import es.uvigo.esei.dai.hybridserver.dao.PageNotFoundException;

import java.util.List;

/**
 * TODO
 */
public abstract class ResourceController {
    protected DAO dao;

    /**
     * TODO DOC
     * @param contenido
     * @return
     * @throws InternalServerErrorException
     */
    public String POST(String contenido) throws InternalServerErrorException {
        String toRet;
        try {
            toRet = this.dao.create(contenido);
        } catch (RuntimeException e) {
            throw new InternalServerErrorException();
        }
        return toRet;
    }


    /**
     * TODO Document once its done
     * @param id
     * @return
     * @throws InternalServerErrorException
     */
    public boolean DELETE(String id) throws InternalServerErrorException {
        boolean toRet = true;
        try {
            this.dao.delete(id);
        } catch (RuntimeException e) {
            throw new InternalServerErrorException();
        } catch (PageNotFoundException e) {
            toRet = false;
        }
        return toRet;
    }

    public String GET(String id) throws RuntimeException {
        try {
            return this.dao.get(id);
        } catch (PageNotFoundException e) {

        }
        return null;
    }


    public List<String> list() throws RuntimeException {
        return this.dao.listUUID();
    }

}

//Plantear como hacer controller
//procesar directamente en controller todo?


//Manejar el http en el clientmanager el resto en el controller?

//El controller maneja esto y devuelve el contenido, el hilo crea las http y enruta