package es.uvigo.esei.dai.hybridserver.webservice;

import es.uvigo.esei.dai.hybridserver.InternalServerErrorException;
import es.uvigo.esei.dai.hybridserver.dao.DAO;
import es.uvigo.esei.dai.hybridserver.PageNotFoundException;
import es.uvigo.esei.dai.hybridserver.dao.htmldao.*;
import es.uvigo.esei.dai.hybridserver.dao.xmldao.*;
import es.uvigo.esei.dai.hybridserver.dao.xsddao.*;
import es.uvigo.esei.dai.hybridserver.dao.xsltdao.*;
import jakarta.jws.WebService;

/**
 * This functions implements all the functions from the HybridServerService Interface,
 * This is the Service Implementation Bean (SEB)
 */
//Las anotaciones de namespace y serviceName son necesarias para la configuración
@WebService(endpointInterface = "es.uvigo.esei.dai.hybridserver.webservice.HybridServerService",
        targetNamespace = "http://hybridserver.dai.esei.uvigo.es/"
        , serviceName = "HybridServerService")
public class HybridServerServiceImpl implements HybridServerService {

    private final HTMLDAO htmldao;
    private final XMLDAO xmldao;
    private final XSDDAO xsddao;
    private final XSLTDAO xsltdao;

    /**
     * Constructor function that creates a new Service Implementation
     *
     * @param url  URL of the service DB
     * @param user User of the service DB
     * @param pass Password of the service DB
     */
    public HybridServerServiceImpl(String url, String user, String pass) {
        this.htmldao = new DBHTMLDAO(url, user, pass);
        this.xmldao = new DBXMLDAO(url, user, pass);
        this.xsddao = new DBXSDDAO(url, user, pass);
        this.xsltdao = new DBXSLTDAO(url, user, pass);
    }

    /**
     * This function gives the corresponding DAO for the corresponding element we are going to take care of
     * @param resource The [element] type
     * @return Returns the dao corresponding to the [element]'s type
     * @throws InternalServerErrorException If there is no dao for the resource given
     */
    private DAO getDAO(String resource) throws InternalServerErrorException{
        //Sin esta linea al ejecutar manualmente los servidores habra fallos al usar webservices por no poder encontrar una clase concreta
        Thread.currentThread().setContextClassLoader(jakarta.xml.bind.JAXBContext.class.getClassLoader());

        DAO dao;
        switch (resource) {
            case "html":
                dao = this.htmldao;
                break;
            case "xml":
                dao = this.xmldao;
                break;
            case "xsd":
                dao = this.xsddao;
                break;
            case "xslt":
                dao = this.xsltdao;
                break;
            default:
                throw new InternalServerErrorException();
        }
        return dao;
    }

    /**
     * This function takes care of returning all the available UUID's for a said [element] type
     *
     * @param resource The [element] type
     * @return A list with all the UUID's from a said [element] type
     * @throws InternalServerErrorException Before something goes ka-put we go ka-boom
     */
    private String[] list(String resource) throws InternalServerErrorException {
        DAO dao = getDAO(resource);
        String[] toRet;
        try {
            toRet = dao.listUUID().toArray(new String[0]);
        } catch (RuntimeException e) {
            throw new InternalServerErrorException();
        }
        return toRet;
    }

    /**
     * This function gives you a list with all the available HTML's giving you its UUIDs
     *
     * @return A list with the UUID's from all the available HTML files
     * @throws InternalServerErrorException before it goes ka-put we go ka-boom
     */
    @Override
    public String[] listHTML() throws InternalServerErrorException {
        return this.list("html");
    }

    /**
     * This function gives you a list with all the available XMLs giving you its UUIDs
     *
     * @return A list with the UUID's from all the available XML files
     * @throws InternalServerErrorException before it goes ka-put we go ka-boom
     */
    @Override
    public String[] listXML() throws InternalServerErrorException {
        return this.list("xml");
    }

    /**
     * This function gives you a list with all the available XSDs by giving you its UUIDs
     *
     * @return A list with the UUIDs from all the available XSD files
     * @throws InternalServerErrorException before it goes ka-put we go ka-boom
     */
    @Override
    public String[] listXSD() throws InternalServerErrorException {
        return this.list("xsd");
    }

    /**
     * This function gives you a list with all the available XSLTs by giving you its UUIDs
     *
     * @return A list with the UUIDs from all the available XSLT files
     * @throws InternalServerErrorException before it goes ka-put we go ka-boom
     */
    @Override
    public String[] listXSLT() throws InternalServerErrorException {
        return this.list("xslt");
    }

    /**
     * This function takes care of providing an element
     * @param resource The [element] type
     * @param id The element's UUID
     * @return The contents from the elements we are looking for
     * @throws InternalServerErrorException Before it goes ka-put we go ka-boom
     * @throws PageNotFoundException if the UUID provided does not exist
     */
    private String get(String resource, String id) throws InternalServerErrorException,PageNotFoundException {
        DAO dao = getDAO(resource);
        String toRet;
        try {
            toRet = dao.get(id);
        } catch (RuntimeException e) {
            throw new InternalServerErrorException();
        } //PageNotFoundException is not Runtime, is not caught
        return toRet;
    }

    /**
     * This function gives you the HTML file based on the provided UUID (id)
     *
     * @param id UUID of the HTML file you want to access to
     * @return The HTML file you want
     * @throws InternalServerErrorException before it goes ka-put we go ka-boom
     * @throws PageNotFoundException if the UUID provided does not exist
     */
    @Override
    public String getHTML(String id) throws InternalServerErrorException, PageNotFoundException {
        return this.get("html", id);
    }

    /**
     * This function gives you the XML file based on the provided UUID (id)
     *
     * @param id UUID of the XML file you want access to
     * @return The XML file you want
     * @throws InternalServerErrorException before it goes ka-put we go ka-boom
     * @throws PageNotFoundException if the UUID provided does not exist
     */
    @Override
    public String getXML(String id) throws InternalServerErrorException, PageNotFoundException {
        return this.get("xml", id);
    }

    /**
     * This function gives you the XSD file based on the provided UUID (id)
     *
     * @param id UUID of the XSD file you want access to
     * @return The XSD file you want
     * @throws InternalServerErrorException before it goes ka-put we go ka-boom
     * @throws PageNotFoundException if the UUID provided does not exist
     */
    @Override
    public String getXSD(String id) throws InternalServerErrorException, PageNotFoundException {
        return this.get("xsd", id);
    }

    /**
     * This function gives you the XSLT file based on the provided UUID (id)
     *
     * @param id UUID of the XSLT file you want access to
     * @return The XSLT file you want
     * @throws InternalServerErrorException before it goes ka-put we go ka-boom
     * @throws PageNotFoundException if the UUID provided does not exist
     */
    @Override
    public String getXSLT(String id) throws InternalServerErrorException, PageNotFoundException {
        return this.get("xslt", id);
    }

    /**
     * This function gives you the XSD's UUID associated to the XSLT you are looking for
     *
     * @param id UUID of the XSLT
     * @return The UUID from the assigned XSD
     * @throws InternalServerErrorException before it goes ka-put we go ka-boom
     * @throws PageNotFoundException if the UUID provided does not exist
     */
    @Override
    public String getXSDIdByXSLT(String id) throws InternalServerErrorException,PageNotFoundException {
        String toRet;
        try {
            toRet = this.xsltdao.getXSD(id);
        } catch (RuntimeException e) {
            throw new InternalServerErrorException();
        }
        return toRet;
    }

}