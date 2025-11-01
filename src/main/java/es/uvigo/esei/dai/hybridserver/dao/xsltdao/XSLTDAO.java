package es.uvigo.esei.dai.hybridserver.dao.xsltdao;

import es.uvigo.esei.dai.hybridserver.dao.DAO;
import es.uvigo.esei.dai.hybridserver.dao.PageNotFoundException;

/**
 * Created.
 * Interface for a DAO that works with XSLT.
 */
public interface XSLTDAO extends DAO {

    /**
     * Updates the XSD for a given XSLT
     *
     * @param uuid the uuid of the XSL to update
     * @param xsd  the xsd uuid to add
     * @throws PageNotFoundException in case something goes wrong (it goes boom, but no harm on the database)
     */
    void updateXSD(String uuid, String xsd) throws PageNotFoundException;

    /**
     * Returns the XSD of a page by the given uuid
     *
     * @param id The uuid of the page we want to retrieve
     * @return Returns the XSD of the page
     * @throws PageNotFoundException in case something goes wrong (it goes boom, but no harm on the database)
     */
    String getXSD(String id) throws PageNotFoundException;

    /**
     * Creates a new entry for the server's database.
     *
     * @param contenido the XSLT
     * @param xsd       the xsd
     * @return the assigned ID
     * @throws RuntimeException If something goes wrong before it goes kaput we go kaboom
     */
    String create(String contenido, String xsd);

}
