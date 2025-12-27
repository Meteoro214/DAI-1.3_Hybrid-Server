package es.uvigo.esei.dai.hybridserver;


import es.uvigo.esei.dai.hybridserver.controller.*;
import es.uvigo.esei.dai.hybridserver.http.*;

import java.io.*;
import java.net.Socket;

/**
 * This class creates a Thread that represents a Client and takes care of the request
 * Created.
 */
public class ServiceThread implements Runnable {

    private final Socket socket;
    private HTTPRequest request;
    private HTTPResponse response;
    private final HTMLController htmlController;
    private final XMLController xmlController;
    private final XSDController xsdController;
    private final XSLTController xsltController;
    private final XMLTransformer xmlTransformer;


    /**
     * Created.
     * Constructor that initializes an Instance of ServiceThread
     *
     * @param socket         a client's socket
     * @param htmlController the HTML controller
     */
    ServiceThread(Socket socket, HTMLController htmlController, XMLController xmlController, XSDController xsdController, XSLTController xsltController) {
        this.socket = socket;
        this.htmlController = htmlController;
        this.xmlController = xmlController;
        this.xsdController = xsdController;
        this.xsltController = xsltController;
        this.xmlTransformer = new XMLTransformer();
    }

    /**
     * Created.
     * Main function of the ServiceThread, processing the request and sending the corresponding response
     *
     * @throws RuntimeException If something goes wrong before it goes kaput we go kaboom
     */
    @Override
    public void run() {
        try (Socket socket = this.socket; //Para autocloseado
             Reader reader = new InputStreamReader(socket.getInputStream());
             Writer writer = new OutputStreamWriter(socket.getOutputStream())) {

            try {
                request = new HTTPRequest(reader);
                //Procesamiento
                this.procesarRequest();
            } catch (InternalServerErrorException e) {
                crearResponseError(HTTPResponseStatus.S500);
            } catch (HTTPParseException e) {
                crearResponseError(HTTPResponseStatus.S400);
            }

            //Enviar request
            response.print(writer);
        } catch (IOException e) { //del print
            e.printStackTrace();
        }
    }

    /**
     * Created.
     * After getting a request, this function gets the method used and sends it to the
     * corresponding functions to fulfill that request.
     */
    private void procesarRequest() throws InternalServerErrorException {
        switch (this.request.getMethod()) {
            case GET:
                this.GET();
                break;
            case POST:
                this.POST();
                break;
            case DELETE:
                this.DELETE();
                break;
            case HEAD:
            case PUT:
            case TRACE:
            case OPTIONS:
            case CONNECT:
                crearResponseError(HTTPResponseStatus.S400);
                break;
            default:  //should never happen
                throw new InternalServerErrorException();
        }
    }

    /**
     * This defines the logic for how a GET response gets treated
     * If the resource is an XML or any other kind of file it wil send a ba request answer
     * as we are not allowed to tamper with XML/other files
     */
    private void GET() {
        String uuid;
        switch (request.getResourceName()) {
            case "":
                crearResponseDefault();
                break;
            case "html":
                if (request.getResourceParameters().isEmpty()) {
                    crearResponseGETList(htmlController);
                } else {
                    uuid = request.getResourceParameters().get("uuid");
                    if (uuid == null) {
                        crearResponseError(HTTPResponseStatus.S400);
                    } else {
                        String content = htmlController.GET(uuid);
                        if (content == null) {
                            crearResponseError(HTTPResponseStatus.S404);
                        } else {
                            crearResponseGET(content, htmlController);
                        }
                    }
                }
                break;
            case "xml":
                if (request.getResourceParameters().isEmpty()) {
                    crearResponseGETList(xmlController);
                } else {
                    uuid = request.getResourceParameters().get("uuid");
                    if (uuid == null) {
                        crearResponseError(HTTPResponseStatus.S400);
                    } else {
                        String content = xmlController.GET(uuid);
                        if (content == null) {
                            crearResponseError(HTTPResponseStatus.S404);
                        } else {
                            String xslt = request.getResourceParameters().get("xslt");
                            if (xslt == null) { //no xslt requested, returns xml
                                crearResponseGET(content, xmlController);
                            } else { //xslt requested, returns transformed xml
                                procesarXMLconXSLT(content, xslt);
                            }
                        }
                    }
                }
                break;
            case "xsd":
                if (request.getResourceParameters().isEmpty()) {
                    crearResponseGETList(xsdController);
                } else {
                    uuid = request.getResourceParameters().get("uuid");
                    if (uuid == null) {
                        crearResponseError(HTTPResponseStatus.S400);
                    } else {
                        String content = xsdController.GET(uuid);
                        if (content == null) {
                            crearResponseError(HTTPResponseStatus.S404);
                        } else {
                            crearResponseGET(content, xsdController);
                        }
                    }
                }
                break;
            case "xslt":
                if (request.getResourceParameters().isEmpty()) {
                    crearResponseGETList(xsltController);
                } else {
                    uuid = request.getResourceParameters().get("uuid");
                    if (uuid == null) {
                        crearResponseError(HTTPResponseStatus.S400);
                    } else {
                        String content = xsltController.GET(uuid);
                        if (content == null) {
                            crearResponseError(HTTPResponseStatus.S404);
                        } else {
                            crearResponseGET(content, xsltController);
                        }
                    }
                }
                break;
            default:
                crearResponseError(HTTPResponseStatus.S400);
                break;
        }

    }

    /**
     * Created.
     * Creates the corresponding response for the POST Method
     * The corresponding result if the resource is a html
     * 400 (bad response) error code if it's an XML or any other kind of file
     *
     * @throws InternalServerErrorException In case something goes wrong
     */
    private void POST() throws InternalServerErrorException {
        String content;
        switch (request.getResourceName()) {
            case "html":
                content = request.getResourceParameters().get("html");
                if (content == null) {
                    crearResponseError(HTTPResponseStatus.S400);
                } else {
                    String id = htmlController.POST(content);
                    crearResponsePOST(id, htmlController);
                }
                break;
            case "xml":
                content = request.getResourceParameters().get("xml");
                if (content == null) {
                    crearResponseError(HTTPResponseStatus.S400);
                } else {
                    String id = xmlController.POST(content);
                    crearResponsePOST(id, xmlController);
                }
                break;
            case "xsd":
                content = request.getResourceParameters().get("xsd");
                if (content == null) {
                    crearResponseError(HTTPResponseStatus.S400);
                } else {
                    String id = xsdController.POST(content);
                    crearResponsePOST(id, xsdController);

                }
                break;
            case "xslt":
                content = request.getResourceParameters().get("xslt");
                String xsd = request.getResourceParameters().get("xsd");
                if (content == null || xsd == null) {
                    crearResponseError(HTTPResponseStatus.S400);
                } else {
                    if (xsdController.GET(xsd) == null) {
                        crearResponseError(HTTPResponseStatus.S404);
                    } else {
                        String id = xsltController.POST(content, xsd);
                        crearResponsePOST(id, xsltController);
                    }
                }
                break;
            default:
                crearResponseError(HTTPResponseStatus.S400);
                break;
        }
    }

    /**
     * Created.
     * Creates the corresponding responses to the DELETE Method
     * Will generate the following responses if the following situations occur:
     * Error 404 if the element we try to delete does not exist
     * Error 400 if the element we are trying to delete is void or is an XML/other kind of file
     */
    private void DELETE() {
        String uuid;
        switch (request.getResourceName()) {
            case "html":
                uuid = request.getResourceParameters().get(("uuid"));
                if (uuid == null) crearResponseError(HTTPResponseStatus.S400);
                else {
                    boolean borrado = htmlController.DELETE(uuid);
                    if (!borrado) {
                        crearResponseError(HTTPResponseStatus.S404);
                    } else {
                        crearResponseDELETE(uuid, htmlController);
                    }
                }
                break;
            case "xml":
                uuid = request.getResourceParameters().get(("uuid"));
                if (uuid == null) crearResponseError(HTTPResponseStatus.S400);
                else {
                    boolean borrado = xmlController.DELETE(uuid);
                    if (!borrado) {
                        crearResponseError(HTTPResponseStatus.S404);
                    } else {
                        crearResponseDELETE(uuid, xmlController);
                    }
                }
                break;
            case "xsd":
                uuid = request.getResourceParameters().get(("uuid"));
                if (uuid == null) crearResponseError(HTTPResponseStatus.S400);
                else {
                    boolean borrado = xsdController.DELETE(uuid);
                    if (!borrado) {
                        crearResponseError(HTTPResponseStatus.S404);
                    } else {
                        crearResponseDELETE(uuid, xsdController);
                    }
                }
                break;
            case "xslt":
                uuid = request.getResourceParameters().get(("uuid"));
                if (uuid == null) crearResponseError(HTTPResponseStatus.S400);
                else {
                    boolean borrado = xsltController.DELETE(uuid);
                    if (!borrado) {
                        crearResponseError(HTTPResponseStatus.S404);
                    } else {
                        crearResponseDELETE(uuid, xsltController);
                    }
                }
                break;
            default:
                crearResponseError(HTTPResponseStatus.S400);
                break;
        }
    }

    /**
     * Created Pt2.
     * This function takes care of the processing of an XML file by using the corresponding XSLT.
     * Creates the following error codes in the following cases:
     * - 404 if the XSLT's uuid is null, meaning it does not exist
     * - 500 if there's no XSD uuid stored, if this happens I don't know what the hell have you done
     * - 400 if the XSD's uuid is null, meaning there's no XSD associated to the XSLT
     *
     * @param content  The content to process
     * @param xsltUuid The XSLT's uuid
     */
    private void procesarXMLconXSLT(String content, String xsltUuid) {

        //Recuperar el XSLT
        String xslt = xsltController.GET(xsltUuid);
        if (xslt == null) { //No existe el XSLT
            crearResponseError(HTTPResponseStatus.S404);
        } else { //El XSLT existe
            //Recuperar el XSD asociado
            String xsdUuid = xsltController.GETXSD(xsltUuid);
            if (xsdUuid == null) { //El UUID del XSD no esta almacenado
                //Este caso es actualmente imposible
                crearResponseError(HTTPResponseStatus.S500);
            } else { //El UUID existe
                //Recuperar el XSD asociado
                String xsd = xsdController.GET(xsdUuid);
                if (xsd == null) { //No existe el XSD
                    crearResponseError(HTTPResponseStatus.S400);
                } else { //El XSD existe
                    transformarXML(content, xslt, xsd);
                }
            }
        }
    }

    /**
     * Created Pt2.
     * This function takes care of the validation of the XML (via the corresponding XSD) and converts it to and HTML file via the corresponding XSLT
     *
     * @param xml  The XML to convert
     * @param xsd  got knows
     * @param xslt god fuckign knows
     *                                                                                                             TODO do and add throws when implemented
     */
    private void transformarXML(String xml, String xslt, String xsd) {
        try {
            String transformed = xmlTransformer.transform(xml, xslt, xsd);
            if (transformed != null) {
                crearResponseGET(transformed, htmlController);
            } else {
                //No valida
                crearResponseError(HTTPResponseStatus.S400);
            }
        } catch (InternalServerErrorException e) { //Otros errores
            crearResponseError(HTTPResponseStatus.S500);
        }
    }

    /**
     * Created.
     * This function creates the corresponding HTTPResponse for the DELETE method
     * This will be executed only when the deletion process has worked properly, giving an OK response
     */
    private void crearResponseDELETE(String id, ResourceController controller) {
        response = new HTTPResponse();
        this.crearDefaultHeaders(HTTPResponseStatus.S200);
        response.putParameter(HTTPHeaders.CONTENT_TYPE.getHeader(), MIME.TEXT_HTML.getMime());

        //Recupera el contenido a mostrar
        response.setContent(controller.getDeleteResponsePage(id));
    }

    /**
     * Created.
     * This function creates the corresponding HTTPResponse for the GET method
     * This will be executed only when the get process has worked properly, giving an OK response
     */
    private void crearResponseGET(String content, ResourceController controller) {
        response = new HTTPResponse();
        this.crearDefaultHeaders(HTTPResponseStatus.S200);
        response.putParameter(HTTPHeaders.CONTENT_TYPE.getHeader(), controller.getMIME());

        //Recupera el contenido a mostrar
        response.setContent(content);
    }

    /**
     * Created.
     * This function creates the corresponding HTTPResponse for the GET method (get list edition)
     * This will be executed only when the get list process has worked properly, giving an OK response
     */
    private void crearResponseGETList(ResourceController controller) {
        response = new HTTPResponse();
        this.crearDefaultHeaders(HTTPResponseStatus.S200);
        response.putParameter(HTTPHeaders.CONTENT_TYPE.getHeader(), MIME.TEXT_HTML.getMime());

        //Recupera el contenido a mostrar
        response.setContent(controller.GETListResponsePage());
    }

    /**
     * Created.
     * Creates a new HTTPResponse for the POST Method with the code 200 OK
     * This will only execute if the post process has worked properly.
     */
    private void crearResponsePOST(String id, ResourceController controller) {
        response = new HTTPResponse();
        this.crearDefaultHeaders(HTTPResponseStatus.S200);
        response.putParameter(HTTPHeaders.CONTENT_TYPE.getHeader(), MIME.TEXT_HTML.getMime());

        //Recupera el contenido a mostrar
        response.setContent(controller.getPostResponsePage(id));
    }

    /**
     * Implemented.
     * Creates a default HTTPResponse (200 OK)
     */
    private void crearResponseDefault() {
        response = new HTTPResponse();
        this.crearDefaultHeaders(HTTPResponseStatus.S200);
        response.putParameter(HTTPHeaders.CONTENT_TYPE.getHeader(), MIME.TEXT_HTML.getMime());
        response.setContent(htmlController.getDefaultPage());
    }

    /**
     * Implemented.
     * Creates an error HTTResponse for the given code
     */
    private void crearResponseError(HTTPResponseStatus status) {
        response = new HTTPResponse();
        this.crearDefaultHeaders(status);
        response.putParameter(HTTPHeaders.CONTENT_TYPE.getHeader(), MIME.TEXT_HTML.getMime());
        response.setContent(htmlController.getErrorPage(status.getCode()));
    }

    /**
     * Implemented.
     * Creates the default headers for the corresponding HTTPResponse status
     *
     * @param status the HTTP Response status
     */
    private void crearDefaultHeaders(HTTPResponseStatus status) {
        response.setVersion(HTTPHeaders.HTTP_1_1.getHeader());
        response.putParameter(HTTPHeaders.CONNECTION.getHeader(), "close");
        response.setStatus(status);
    }

}