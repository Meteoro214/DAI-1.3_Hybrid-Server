package es.uvigo.esei.dai.hybridserver.webservice;

import es.uvigo.esei.dai.hybridserver.controller.HTMLController;
import es.uvigo.esei.dai.hybridserver.controller.XMLController;
import es.uvigo.esei.dai.hybridserver.controller.XSDController;
import es.uvigo.esei.dai.hybridserver.controller.XSLTController;
import jakarta.jws.WebService;

/**
 * TODO Implement & document
 */
@WebService(endpointInterface ="es.uvigo.esei.dai.hybridserver.webservice.HybridServerService",
targetNamespace = "http://hybridserver.dai.esei.uvigo.es/"
,serviceName = "HybridServerService")
public class HybridServerServiceImpl implements HybridServerService {

    private final HTMLController htmlController;
    private final XMLController xmlController;
    private final XSDController xsdController;
    private final XSLTController xsltController;

    public HybridServerServiceImpl(HTMLController htmlController,
                                   XMLController xmlController,
                                   XSDController xsdController,
                                   XSLTController xsltController) {
        this.htmlController = htmlController;
        this.xmlController = xmlController;
        this.xsdController = xsdController;
        this.xsltController = xsltController;
    }

}
