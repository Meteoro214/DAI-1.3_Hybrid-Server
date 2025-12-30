package es.uvigo.esei.dai.hybridserver.controller;

import es.uvigo.esei.dai.hybridserver.InternalServerErrorException;
import es.uvigo.esei.dai.hybridserver.dao.DAO;
import es.uvigo.esei.dai.hybridserver.dao.PageNotFoundException;
import es.uvigo.esei.dai.hybridserver.http.MIME;
import es.uvigo.esei.dai.hybridserver.webservice.ServiceHandler;

import java.util.List;
import java.util.Map;

/**
 * This class holds the inner logic to the different implemented HTTP methods
 */
public abstract class ResourceController {

    private static final String DEFAULT_PAGE = "<!DOCTYPE html><html><head><meta charset='UTF-8'>" +
            "<title>Bienvenida</title></head><body>" +
            "<h1>Hybrid Server</h1><br>" +
            "<h2>Grupo 1.3</h2><br>" +
            "<h3>Desarrollado por:<br>" +
            "Daniel Fabián Rodríguez Lorenzo<br>" +
            "Tatiana María Quintas Rodríguez<br>" +
            "<br><br><a href=\"/html\">Listado de Paginas HTML</a>" +
            "<br><br><a href=\"/xml\">Listado de Paginas XML</a>" +
            "<br><br><a href=\"/xsd\">Listado de Paginas XSD</a>" +
            "<br><br><a href=\"/xslt\">Listado de Paginas XSLT</a>" +
            "</h3></body></html>";
    private static final String ERROR_PAGE_START = "<!DOCTYPE html><html><head><meta charset='UTF-8'>" +
            "<title>Error</title></head><body>" +
            "<h3>Se ha producido un error con código de error: "; //error code
    protected static final String PAGE_ENDING = "</h3></body></html>";
    protected final DAO dao;
    protected final ServiceHandler serviceHandler;
    protected final MIME mimeType;
    protected final String resourceName;
    protected final String DELETE_PAGE_START;
    protected final String POST_PAGE_START;
    protected final String LIST_PAGE_START;

    protected ResourceController(DAO dao, ServiceHandler serviceHandler, MIME mimeType, String resourceName
            , String DELETE_PAGE_START, String POST_PAGE_START, String LIST_PAGE_START) {
        this.dao = dao;
        this.mimeType = mimeType;
        this.serviceHandler = serviceHandler;
        this.resourceName = resourceName;
        this.DELETE_PAGE_START = DELETE_PAGE_START;
        this.POST_PAGE_START = POST_PAGE_START;
        this.LIST_PAGE_START = LIST_PAGE_START;
    }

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
     * Gets the selected element given by the provided ID
     *
     * @param id The uuid of the element to obtain
     * @return toRet Return whether the action was executed properly or if something failed
     * @throws InternalServerErrorException in case something goes wrong so it goes KABOOM
     */
    protected String localGET(String id) throws InternalServerErrorException {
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

    /**
     * Gets the selected element given by the provided ID
     *
     * @param id The uuid of the element to obtain
     * @return toRet Return whether the action was executed properly or if something failed
     * @throws InternalServerErrorException in case something goes wrong so it goes KABOOM
     */
    public String GET(String id) throws InternalServerErrorException {
        InternalServerErrorException localError = null;
        String toRet = null;
        //Local Get
        try {
            toRet = this.localGET(id);
        } catch (InternalServerErrorException e) {
            localError = e;
        }
        //WebService Get
        if (toRet == null) {
            toRet = serviceHandler.get(resourceName, id);
        }
        //If page not found and local error happened, throw the exception
        if (toRet == null && localError != null) throw localError;
        // If no local error, return the page OR null
        return toRet;
    }

    /**
     * Deletes the selected element given by the provided ID
     *
     * @param id the uuid of the element to delete
     * @return toRet Returns whether the action was executed correctly or if something failed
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
     * Gets the selected element given by the provided ID
     * Creates a list with all the pages available to look around on the server
     *
     * @return toRet Returns a list with all the available pages
     * @throws InternalServerErrorException in case something goes wrong so it goes KABOOM
     */
    public List<String> list() throws InternalServerErrorException {
        List<String> toRet;
        try {
            toRet = this.dao.listUUID();
        } catch (RuntimeException e) {
            throw new InternalServerErrorException();
        }
        return toRet;
    }

    /**
     * This function returns the Default Page of the Controller (Welcome Page)
     *
     * @return Welcome Page
     */
    public String getDefaultPage() {
        return DEFAULT_PAGE;
    }

    /**
     * This function returns the Default Page of the Controller (Welcome Page)
     *
     * @return Error Page
     */
    public String getErrorPage(int code) {
        return ERROR_PAGE_START + code + PAGE_ENDING;
    }

    /**
     * This gets the response page after a POST request was performed properly
     *
     * @param id The id of the response page
     * @return returns a new String with the code of the response page
     */
    public String getPostResponsePage(String id) {
        return POST_PAGE_START + crearHiperLink(id) + PAGE_ENDING;
    }

    /**
     * This gets the response page after a DELETE request was performed properly
     *
     * @param id the id of the response page
     * @return Returns a new String with the code of the response page
     */
    public String getDeleteResponsePage(String id) {
        return DELETE_PAGE_START + id + PAGE_ENDING;
    }

    /**
     * This creates a page where the user can see all the available pages they can go to
     *
     * @return Returns a new String with the code of the response page linking all the available pages
     */
    public String GETListResponsePage() throws InternalServerErrorException {
        StringBuilder sb = new StringBuilder();
        //Local List
        sb.append(this.buildLocalList());
        // WebService List
        Map<String, List<String>> serverPages = serviceHandler.list(resourceName);
        sb.append(this.buildRemoteLists(serverPages));
        return LIST_PAGE_START + sb.toString() + PAGE_ENDING;
    }

    /**
     * This function creates a list of URLs from a said resource
     *
     * @return A formatted HTML code listing all the available files on the said resource (local)
     */
    protected String buildLocalList() throws InternalServerErrorException {
        StringBuilder sb = new StringBuilder("<br>");
        List<String> ids = this.list();
        if (ids.isEmpty()) {
            sb.append("No se han encontrado paginas");
        } else {
            for (String id : ids) {
                sb.append(this.crearHiperLink(id)).append("<br>");
            }
        }
        return sb.toString();
    }

    /**
     * This function creates a list of all the URLs available from all the servers
     * The list will also indicate if a server is down (could not connect to it) or if the server has currently no available pages
     *
     * @param serverPages A map containing all the pages available for each server
     * @return A formatted HTML code listing all the available pages from each server
     */
    protected String buildRemoteLists(Map<String, List<String>> serverPages) {
        StringBuilder sb = new StringBuilder();
        for (String serverName : serverPages.keySet()) {
            sb.append("</h3><h1>");
            sb.append(serverName);
            sb.append("</h1><h3><br>");

            List<String> pages = serverPages.get(serverName);
            if (pages == null) {
                // Service could not connect
                sb.append("No ha sido posible conectarse al servidor");
            } else {
                if (pages.isEmpty()) {
                    sb.append("No se han encontrado paginas");
                } else {
                    for (String page : pages) {
                        sb.append(page).append("<br>");
                    }
                }
            }
        }
        return sb.toString();
    }

    /**
     * Creates a URL
     *
     * @param id The UUID of the page to create the URL for
     * @return A new String containing the page's hyperlinked URL
     */
    protected String crearHiperLink(String id) {
        return "<a href=\"" + resourceName + "?uuid=" + id + "\">" + id + "</a>";
    }

    /**
     * Returns the corresponding MIME type
     *
     * @return the MIME type
     */
    public String getMIME() {
        return this.mimeType.getMime();
    }

}