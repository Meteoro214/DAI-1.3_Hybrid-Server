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
     * This function gives you a list with all the HTML's available
     *
     * @return Returns a list with all the HTML's available
     * @throws InternalServerErrorException before it goes ka-put we go ka-boom
     */
    List<String> listHTML() throws InternalServerErrorException;

    /**
     * This function gives you a list with all the XML's available
     *
     * @return Returns a list with all the XML's available
     * @throws InternalServerErrorException before it goes ka-put we go ka-boom
     */
    List<String> listXML() throws InternalServerErrorException;

    /**
     * This functions gives you a list with all the XSD's available
     *
     * @return Returns a list with all the XSD's available
     * @throws InternalServerErrorException before it goes ka-put we go ka-boom
     */
    List<String> listXSD() throws InternalServerErrorException;

    /**
     * This functions gives you a list with all the XSLT's available
     *
     * @return Returns a list with all the XSLT's available
     * @throws InternalServerErrorException before it goes ka-put we go ka-boom
     */
    List<String> listXSLT() throws InternalServerErrorException;

    //Si no existen da null los get

    /**
     * This function takes care of giving the HTML code from the specified id
     *
     * @param id
     * @return
     * @throws InternalServerErrorException before it goes ka-put we go ka-boom
     */
    String getHTML(String id) throws InternalServerErrorException;


    /**
     * TODO
     *
     * @param id
     * @return
     * @throws InternalServerErrorException before it goes ka-put we go ka-boom
     */
    String getXML(String id) throws InternalServerErrorException;

    /**
     * TODO
     *
     * @param id
     * @return
     * @throws InternalServerErrorException before it goes ka-put we go ka-boom
     */
    String getXSD(String id) throws InternalServerErrorException;

    /**
     * TODO
     *
     * @param id
     * @return
     * @throws InternalServerErrorException before it goes ka-put we go ka-boom
     */
    String getXSLT(String id) throws InternalServerErrorException;

    /*UUID del XSD asociado a un XSLT dado el UUID del XSLT.*/

    /**
     * TODO
     *
     * @param id
     * @return
     * @throws InternalServerErrorException before it goes ka-put we go ka-boom
     */
    String getXSDIdByXSLT(String id) throws InternalServerErrorException;

}
