package es.uvigo.esei.dai.hybridserver.webservice;

import es.uvigo.esei.dai.hybridserver.controller.InternalServerErrorException;
import es.uvigo.esei.dai.hybridserver.dao.PageNotFoundException;
import jakarta.jws.WebService;
import jakarta.jws.soap.SOAPBinding;

import java.util.List;

/**
 * This interface defines the functions that are implemented in HybridServiceImpl, defining
 * the main logic for the services
 */
@WebService
@SOAPBinding(style = SOAPBinding.Style.RPC)
public interface HybridServerService {

    //No puede serializar listas

    /**
     * This function gives you a list with all the available HTML's giving you its UUIDs
     * @return A list with the UUID's from all the available HTML files
     * @throws InternalServerErrorException before it goes ka-put we go ka-boom
     */
    String[] listHTML() throws InternalServerErrorException;

    /**
     * This function gives you a list with all the available XMLs giving you its UUIDs
     * @return A list with the UUID's from all the available XML files
     * @throws InternalServerErrorException before it goes ka-put we go ka-boom
     */
    String[] listXML() throws InternalServerErrorException;

    /**
     * This function gives you a list with all the available XSDs by giving you its UUIDs
     * @return A list with the UUIDs from all the available XSD files
     * @throws InternalServerErrorException before it goes ka-put we go ka-boom
     */
    String[] listXSD() throws InternalServerErrorException;

    /**
     * This function gives you a list with all the available XSLTs by giving you its UUIDs
     * @return A list with the UUIDs from all the available XSLT files
     * @throws InternalServerErrorException before it goes ka-put we go ka-boom
     */
    String[] listXSLT() throws InternalServerErrorException;

    //Si no existen da null los get

    /**
     * This function gives you the HTML file based on the provided UUID (id)
     * @param id UUID of the HTML file you want to access to
     * @return The HTML file you want or null if the UUID provided does not exist
     * @throws InternalServerErrorException before it goes ka-put we go ka-boom
     */
    String getHTML(String id) throws InternalServerErrorException, PageNotFoundException;


    /**
     * This function gives you the XML file based on the provided UUID (id)
     * @param id UUID of the XML file you want access to
     * @return The XML file you want or null if the UUID provided does not exist
     * @throws InternalServerErrorException before it goes ka-put we go ka-boom
     */
    String getXML(String id) throws InternalServerErrorException, PageNotFoundException;

    /**
     * This function gives you the XSD file based on the provided UUID (id)
     * @param id UUID of the XSD file you want access to
     * @return The XSD file you want or null if the UUID provided does nto exist
     * @throws InternalServerErrorException before it goes ka-put we go ka-boom
     */
    String getXSD(String id) throws InternalServerErrorException, PageNotFoundException;

    /**
     * This function gives you the XSLT file based on the provided UUID (id)
     * @param id UUID of the XSLT file you want access to
     * @return The XSLT file you want or null if the UUID provided does not exist
     * @throws InternalServerErrorException before it goes ka-put we go ka-boom
     */
    String getXSLT(String id) throws InternalServerErrorException, PageNotFoundException;

    /*UUID del XSD asociado a un XSLT dado el UUID del XSLT.*/

    /**
     * This function gives you the XSD's UUID associated to the XSLT you are looking for
     * @param id UUID of the XSLT
     * @return The UUID from the assigned XSD or null of the UUID provided does not exist
     * @throws InternalServerErrorException before it goes ka-put we go ka-boom
     */
    String getXSDIdByXSLT(String id) throws InternalServerErrorException, PageNotFoundException;

}
