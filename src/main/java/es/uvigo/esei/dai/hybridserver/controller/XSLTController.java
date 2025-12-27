package es.uvigo.esei.dai.hybridserver.controller;

import es.uvigo.esei.dai.hybridserver.dao.PageNotFoundException;
import es.uvigo.esei.dai.hybridserver.dao.xsltdao.*;
import es.uvigo.esei.dai.hybridserver.http.MIME;
import es.uvigo.esei.dai.hybridserver.webservice.ServiceHandler;

import java.util.List;
import java.util.Map;

/**
 * Created.
 * Class that implements a controller for XSLT resources.
 */
public class XSLTController extends ResourceController {

    private ServiceHandler serviceHandler;
    private static final String DELETE_PAGE_START = "<!DOCTYPE html><html><head><meta charset='UTF-8'>" +
            "<title>DELETE</title></head><body>" +
            "<h3>Se ha borrado la pagina XSLT con ID: "; // + id
    private static final String POST_PAGE_START = "<!DOCTYPE html><html><head><meta charset='UTF-8'>" +
            "<title>POST</title></head><body>" +
            "<h3>Se ha creado la pagina XSLT con el siguiente ID: "; // + hiperenlace
    private static final String LIST_PAGE_START = "<!DOCTYPE html><html><head><meta charset='UTF-8'>" +
            "<title>GET List</title></head><body>" +
            "<h3>Paginas XSLT disponibles en los servidores:</h3>" +
            "<h1>Local Server</h1>" +
            "<h3>"; // +  crear la lista

    /**
     * This creates a new Instance of the database so we can later on connect to it
     *
     * @param url  url of where the database is located to
     * @param user username to access the database
     * @param pass password to access the database
     */
    public XSLTController(String url, String user, String pass, ServiceHandler serviceHandler) {
        super.dao = new DBXSLTDAO(url, user, pass);
        this.serviceHandler = serviceHandler;
    }

    /**
     * This gets the response page after a POST request was performed properly
     *
     * @param id The id of the response page
     * @return returns a new String with the code of the response page
     */
    @Override
    public String getPostResponsePage(String id) {
        return POST_PAGE_START + crearHiperLink(id) + PAGE_ENDING;
    }


    /**
     * This gets the response page after a DELETE request was performed properly
     *
     * @param id the id of the response page
     * @return Returns a new String with the code of the response page
     */
    @Override
    public String getDeleteResponsePage(String id) {
        return DELETE_PAGE_START + id + PAGE_ENDING;
    }

    /**
     * This creates a page where the user can see all the available pages they can go to
     *
     * @return Returns a new String with the code of the response page linking all the available pages
     */
    @Override
    public String GETListResponsePage() {
        StringBuilder sb = new StringBuilder();
        //Local List
        sb.append(localList());
        // WebService List
        Map<String, List<String>> serverPages = serviceHandler.listXSLT();
        sb.append(super.buildRemoteLists(serverPages));
        return LIST_PAGE_START + sb.toString() + PAGE_ENDING;
    }

    /**
     * Creates the content and adds it to the dao
     *
     * @param contenido the content that needs to be added
     * @param xsd       the xsd that needs to be added
     * @return returns whether the action was done properly or not
     * @throws InternalServerErrorException in case something goes boom
     */
    public String POST(String contenido, String xsd) throws InternalServerErrorException {
        String toRet;
        try {
            toRet = ((XSLTDAO) this.dao).create(contenido, xsd);
        } catch (RuntimeException e) {
            throw new InternalServerErrorException();
        }
        return toRet;
    }

    /**
     * Gets the selected element given by the provided ID
     *
     * @param id The uuid of the element to obtain
     * @return toRet Return whether the action was executed properly or if something failed
     * @throws InternalServerErrorException in case something goes wrong so it goes KABOOM
     */
    @Override
    public String GET(String id) throws InternalServerErrorException {
        InternalServerErrorException localError = null;
        String toRet = null;

        //Local Get
        try {
            toRet = super.GET(id);
        } catch (InternalServerErrorException e) {
            localError = e;
        }

        //WebService Get
        if (toRet == null) {
            toRet = serviceHandler.getXSLT(id);
        }

        //If page not found and local error happened, throw the exception
        if (toRet == null && localError != null) throw localError;
        // If no local error, return the page OR null
        return toRet;
    }

    /**
     * Gets the selected element given by the provided ID
     *
     * @param id The uuid of the element to obtain
     * @return toRet Return whether the action was executed properly or if something failed
     * @throws InternalServerErrorException in case something goes wrong so it goes KABOOM
     */
    public String GETXSD(String id) throws InternalServerErrorException {
        InternalServerErrorException localError = null;
        String toRet = null;

        //Local Get
        try {
            toRet = this.localGETXSD(id);
        } catch (InternalServerErrorException e) {
            localError = e;
        }

        //WebService Get
        if (toRet == null) {
            toRet = serviceHandler.getXSDIdByXSLT(id);
        }

        //If page not found and local error happened, throw the exception
        if (toRet == null && localError != null) throw localError;
        // If no local error, return the page OR null
        return toRet;
    }

    /**
     * Gets the selected element given by the provided ID
     *
     * @param id The uuid of the element to obtain
     * @return toRet Return whether the action was executed properly or if something failed
     * @throws InternalServerErrorException in case something goes wrong so it goes KABOOM
     */
    private String localGETXSD(String id) throws InternalServerErrorException {
        String toRet;
        try {
            toRet = ((XSLTDAO) this.dao).getXSD(id);
        } catch (RuntimeException e) {
            throw new InternalServerErrorException();
        } catch (PageNotFoundException e) {
            toRet = null;
        }
        return toRet;
    }

    /**
     * TODO doc
     *
     * @return
     */
    private String localList() {
        StringBuilder sb = new StringBuilder("<br>");
        List<String> ids = super.list();
        for (String id : ids) {
            sb.append(this.crearHiperLink(id)).append("<br>");
        }
        return sb.toString();

    }

    /**
     * Creates a URL
     *
     * @param id THe if of the page to create the URL for
     * @return A new String containing the page's hyperlinked URL
     */
    @Override
    protected String crearHiperLink(String id) {
        return "<a href=\"xslt?uuid=" + id + "\">" + id + "</a>";
    }

    /**
     * Returns the corresponding MIME type
     *
     * @return the MIME type
     */
    @Override
    public String getMIME() {
        return MIME.APPLICATION_XML.getMime();
    }
}
