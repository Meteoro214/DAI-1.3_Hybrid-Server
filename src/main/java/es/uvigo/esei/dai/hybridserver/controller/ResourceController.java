package es.uvigo.esei.dai.hybridserver.controller;

import es.uvigo.esei.dai.hybridserver.dao.DAO;
import es.uvigo.esei.dai.hybridserver.dao.PageNotFoundException;

import java.util.List;

/**
 * TODO docyument
 */
public abstract class ResourceController {
    protected DAO dao;

    /**
     * Creates the content and adds it to the dao
     *
     * @param contenido the content that needs to be added
     * @return returns whether the action was done properly or not
     * @throws InternalServerErrorException in case something goes boom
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
     * Deleted the selected elemento by the provided ID
     *
     * @param id the uuid of the element to delete
     * @return toRet Returns whether the action was executed correctly of something failed
     * @throws InternalServerErrorException in case something goes wrong so it goes KABOOM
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

    /**
     *
     *
     */
    public String GET(String id) throws InternalServerErrorException {
        String toRet;
        try {
            toRet = this.dao.get(id);
        } catch (RuntimeException e) {
            throw new InternalServerErrorException();
        } catch (PageNotFoundException e) {
            toRet = null;
        }
        return toRet;
    }


    public List<String> list() throws InternalServerErrorException {
        List<String> toRet;
        try{
            toRet = this.dao.listUUID();
        } catch (RuntimeException e) {
            throw new InternalServerErrorException();
        }
        return toRet;
    }

}