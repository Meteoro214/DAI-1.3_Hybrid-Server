package es.uvigo.esei.dai.hybridserver.webservice;

import es.uvigo.esei.dai.hybridserver.controller.InternalServerErrorException;
import jakarta.jws.WebService;
import jakarta.jws.soap.SOAPBinding;

import java.util.List;

/**
 * TODO  document
 */
@WebService
@SOAPBinding(style = SOAPBinding.Style.RPC)
public interface HybridServerService {

    /**
     *  TODO
     *
     * @return
     * @throws InternalServerErrorException
     */
    List<String> listHTML() throws InternalServerErrorException;

    /**
     *
     * TODO
     * @return
     * @throws InternalServerErrorException
     */
    List<String> listXML() throws InternalServerErrorException;

    /**
     * TODO
     * @return
     * @throws InternalServerErrorException
     */
    List<String> listXSD() throws InternalServerErrorException;

    /**
     *  TODO
     * @return
     * @throws InternalServerErrorException
     */
    List<String> listXSLT() throws InternalServerErrorException;

    //Si no existen da null los get


    /**
     *
     * TODO
     * @param id
     * @return
     * @throws InternalServerErrorException
     */
    String getHTML(String id) throws InternalServerErrorException;


    /**
     * TODO
     * @param id
     * @return
     * @throws InternalServerErrorException
     */
    String getXML(String id) throws InternalServerErrorException;

    /**
     * TODO
     * @param id
     * @return
     * @throws InternalServerErrorException
     */
    String getXSD(String id) throws InternalServerErrorException;

    /**
     * TODO
     * @param id
     * @return
     * @throws InternalServerErrorException
     */
    String getXSLT(String id) throws InternalServerErrorException;

    /*

UUID del XSD asociado a un XSLT dado el UUID del XSLT.*/

    /**
     * TODO
     * @param id
     * @return
     * @throws InternalServerErrorException
     */
    String getXSDIdByXSLT(String id) throws InternalServerErrorException;

}
