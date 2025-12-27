package es.uvigo.esei.dai.hybridserver.webservice;

import es.uvigo.esei.dai.hybridserver.controller.InternalServerErrorException;
import es.uvigo.esei.dai.hybridserver.dao.PageNotFoundException;
import es.uvigo.esei.dai.hybridserver.dao.htmldao.*;
import es.uvigo.esei.dai.hybridserver.dao.xmldao.*;
import es.uvigo.esei.dai.hybridserver.dao.xsddao.*;
import es.uvigo.esei.dai.hybridserver.dao.xsltdao.*;
import jakarta.jws.WebService;

import java.util.List;

/**
 *  This functions implements all the functions from the HybridServerService Interface
 */
@WebService(endpointInterface = "es.uvigo.esei.dai.hybridserver.webservice.HybridServerService",
        targetNamespace = "http://hybridserver.dai.esei.uvigo.es/"
        , serviceName = "HybridServerService")
public class HybridServerServiceImpl implements HybridServerService {

    private final HTMLDAO htmldao;
    private final XMLDAO xmldao;
    private final XSDDAO xsddao;
    private final XSLTDAO xsltdao;

    /**
<<<<<<< Updated upstream
     * TODO
     *
     * @param url
     * @param user
     * @param pass
=======
     * Constructor function that creates a new Service Implementation
     * @param url URL of the service
     * @param user User of the service
     * @param pass Password of the service
>>>>>>> Stashed changes
     */
    public HybridServerServiceImpl(String url, String user, String pass) {
        this.htmldao = new DBHTMLDAO(url, user, pass);
        this.xmldao = new DBXMLDAO(url, user, pass);
        this.xsddao = new DBXSDDAO(url, user, pass);
        this.xsltdao = new DBXSLTDAO(url, user, pass);
    }


    /**
<<<<<<< Updated upstream
     * TODO
     *
     * @return
=======
     * This function gives you a list with all the available HTML's giving you its UUIDs
     * @return A list with the UUID's from all the available HTML files
>>>>>>> Stashed changes
     * @throws InternalServerErrorException before it goes ka-put we go ka-boom
     */
    @Override
    public List<String> listHTML() throws InternalServerErrorException {
        List<String> toRet;
        try {
            toRet = this.htmldao.listUUID();
        } catch (RuntimeException e) {
            throw new InternalServerErrorException();
        }
        return toRet;
    }

    /**
<<<<<<< Updated upstream
     * TODO
     *
     * @return
=======
     * This function gives you a list with all the available XML's giving you its UUIDs
     * @return A list with the UUID's from all the available XML files
>>>>>>> Stashed changes
     * @throws InternalServerErrorException before it goes ka-put we go ka-boom
     */
    @Override
    public List<String> listXML() throws InternalServerErrorException {
        List<String> toRet;
        try {
            toRet = this.xmldao.listUUID();
        } catch (RuntimeException e) {
            throw new InternalServerErrorException();
        }
        return toRet;
    }

    /**
<<<<<<< Updated upstream
     * TODO
     *
     * @return
=======
     * This function gives you a list with all the available XSD's by giving you its UUIDs
     * @return A list with the UUIDs from all the available XSD files
>>>>>>> Stashed changes
     * @throws InternalServerErrorException before it goes ka-put we go ka-boom
     */
    @Override
    public List<String> listXSD() throws InternalServerErrorException {
        List<String> toRet;
        try {
            toRet = this.xsddao.listUUID();
        } catch (RuntimeException e) {
            throw new InternalServerErrorException();
        }
        return toRet;
    }

    /**
<<<<<<< Updated upstream
     * TODO
     *
     * @return
=======
     * This function gives you a list with all the available XSLTs by giving you its UUIDs
     * @return A list with the UUIDs from all the available XSLT files
>>>>>>> Stashed changes
     * @throws InternalServerErrorException before it goes ka-put we go ka-boom
     */
    @Override
    public List<String> listXSLT() throws InternalServerErrorException {
        List<String> toRet;
        try {
            toRet = this.xsltdao.listUUID();
        } catch (RuntimeException e) {
            throw new InternalServerErrorException();
        }
        return toRet;
    }

    /**
<<<<<<< Updated upstream
     * TODO
     *
     * @param id
     * @return
=======
     * This function gives you the HTML file based on the provided UUID (id)
     * @param id UUID of the HTML file you want to access to
     * @return The HTML file you want or null if the UUID provided does not exist
>>>>>>> Stashed changes
     * @throws InternalServerErrorException before it goes ka-put we go ka-boom
     */
    @Override
    public String getHTML(String id) throws InternalServerErrorException {
        String toRet;
        try {
            toRet = this.htmldao.get(id);
        } catch (RuntimeException e) {
            throw new InternalServerErrorException();
        } catch (PageNotFoundException e) {
            toRet = null;
        }
        return toRet;
    }

    /**
<<<<<<< Updated upstream
     * TODO
     *
     * @param id
     * @return
=======
     * This function gives you the XML file based on the provided UUID (id)
     * @param id UUID of the XML file you want access to
     * @return The XML file you want or null if the UUID provided does not exist
>>>>>>> Stashed changes
     * @throws InternalServerErrorException before it goes ka-put we go ka-boom
     */
    @Override
    public String getXML(String id) throws InternalServerErrorException {
        String toRet;
        try {
            toRet = this.xmldao.get(id);
        } catch (RuntimeException e) {
            throw new InternalServerErrorException();
        } catch (PageNotFoundException e) {
            toRet = null;
        }
        return toRet;
    }

    /**
<<<<<<< Updated upstream
     * TODO
     *
     * @param id
     * @return
=======
     * This function gives you the XSD file based on the provided UUID (id)
     * @param id UUID of the XSD file you want access to
     * @return The XSD file you want or null if the UUID provided does nto exist
>>>>>>> Stashed changes
     * @throws InternalServerErrorException before it goes ka-put we go ka-boom
     */
    @Override
    public String getXSD(String id) throws InternalServerErrorException {
        String toRet;
        try {
            toRet = this.xsddao.get(id);
        } catch (RuntimeException e) {
            throw new InternalServerErrorException();
        } catch (PageNotFoundException e) {
            toRet = null;
        }
        return toRet;
    }

    /**
<<<<<<< Updated upstream
     * TODO
     *
     * @param id
     * @return
=======
     * This function gives you the XSLT file based on the provided UUID (id)
     * @param id UUID of the XSLT file you want access to
     * @return The XSLT file you want or null if the UUID provided does not exist
>>>>>>> Stashed changes
     * @throws InternalServerErrorException before it goes ka-put we go ka-boom
     */
    @Override
    public String getXSLT(String id) throws InternalServerErrorException {
        String toRet;
        try {
            toRet = this.xsltdao.get(id);
        } catch (RuntimeException e) {
            throw new InternalServerErrorException();
        } catch (PageNotFoundException e) {
            toRet = null;
        }
        return toRet;
    }

    /**
<<<<<<< Updated upstream
     * TODO
     *
     * @param id
     * @return
=======
     * This function gives you the XSD's UUID associated to the XSLT you are looking for
     * @param id UUID of the XSLT
     * @return The UUID from the assigned XSD or null of the UUID provided does not exist
>>>>>>> Stashed changes
     * @throws InternalServerErrorException before it goes ka-put we go ka-boom
     */
    @Override
    public String getXSDIdByXSLT(String id) throws InternalServerErrorException {
        String toRet;
        try {
            toRet = this.xsltdao.getXSD(id);
        } catch (RuntimeException e) {
            throw new InternalServerErrorException();
        } catch (PageNotFoundException e) {
            toRet = null;
        }
        return toRet;
    }

}
