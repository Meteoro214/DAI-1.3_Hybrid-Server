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
 * TODO Implement & document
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
     * TODO
     *
     * @param url
     * @param user
     * @param pass
     */
    public HybridServerServiceImpl(String url, String user, String pass) {
        this.htmldao = new DBHTMLDAO(url, user, pass);
        this.xmldao = new DBXMLDAO(url, user, pass);
        this.xsddao = new DBXSDDAO(url, user, pass);
        this.xsltdao = new DBXSLTDAO(url, user, pass);
    }


    /**
     * TODO
     *
     * @return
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
     * TODO
     *
     * @return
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
     * TODO
     *
     * @return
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
     * TODO
     *
     * @return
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
     * TODO
     *
     * @param id
     * @return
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
     * TODO
     *
     * @param id
     * @return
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
     * TODO
     *
     * @param id
     * @return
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
     * TODO
     *
     * @param id
     * @return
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
     * TODO
     *
     * @param id
     * @return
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
