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


    /**
     * Created.
     * Constructor that initializes an Instance of ServiceThread
     *
     * @param socket         a client's socket
     * @param htmlController the HTML controller
     */
    ServiceThread(Socket socket, HTMLController htmlController) {
        this.socket = socket;
        this.htmlController = htmlController;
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
                this.crearResponse500();
            } catch (HTTPParseException e) {
                this.crearResponse400();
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
                //this.crearResponse501(); deprecated
                throw new InternalServerErrorException();
        }
    }

    /**
     * This defines the logic for how a GET response gets treated
     * If the resource is an XML or any other kind of file it wil send a ba request answer
     * as we are not allowed to tamper with XML/other files
     */
    private void GET() {
        switch (getResource()) {
            case "/":
                crearResponseDefault();
                break;
            case "html":
                if (request.getResourceParameters().isEmpty()) {
                    crearResponseGETList();
                } else {
                    String uuid = request.getResourceParameters().get("uuid");
                    if (uuid == null) {
                        crearResponse400();
                    } else {
                        String content = htmlController.GET(uuid);
                        if (content == null) {
                            crearResponse404();
                        } else {
                            crearResponseGET(content);
                        }
                    }
                }
                break;
            case "xml":
            default:
                this.crearResponse400();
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
        switch (getResource()) {
            case "html":
                String content = request.getResourceParameters().get("html");
                if (content == null) {
                    this.crearResponse400();
                } else {
                    String id = htmlController.POST(content);
                    crearResponsePOST(id);

                }
                break;
            case "xml":
            default:
                this.crearResponse400();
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
        switch (getResource()) {
            case "html":
                String uuid = request.getResourceParameters().get(("uuid"));
                if (uuid == null) this.crearResponse400();
                else {
                    boolean borrado = htmlController.DELETE(uuid);
                    if (!borrado) {
                        crearResponse404();
                    } else {
                        crearResponseDELETE(uuid);
                    }
                }
                break;
            case "xml":
            default:
                this.crearResponse400();
                break;
        }
    }

    /**
     * Created.
     * This function creates the corresponding HTTPResponse for the DELETE method
     * This will be executed only when the deletion process has worked properly, giving an OK response
     */
    private void crearResponseDELETE(String id) {
        response = new HTTPResponse();
        this.crearDefaultHeaders(HTTPResponseStatus.S200);

        //Recupera el contenido a mostrar
        response.putParameter(HTTPHeaders.CONTENT_TYPE.getHeader(), MIME.TEXT_HTML.getMime());
        response.setContent(htmlController.getDeleteResponsePage(id));
    }

    /**
     * Created.
     * This function creates the corresponding HTTPResponse for the GET method
     * This will be executed only when the get process has worked properly, giving an OK response
     */
    private void crearResponseGET(String content) {
        response = new HTTPResponse();
        this.crearDefaultHeaders(HTTPResponseStatus.S200);

        //Recupera el contenido a mostrar
        response.putParameter(HTTPHeaders.CONTENT_TYPE.getHeader(), MIME.TEXT_HTML.getMime());
        response.setContent(content);
    }

    /**
     * Created.
     * This function creates the corresponding HTTPResponse for the GET method (get list edition)
     * This will be executed only when the get list process has worked properly, giving an OK response
     */

    private void crearResponseGETList() {
        response = new HTTPResponse();
        this.crearDefaultHeaders(HTTPResponseStatus.S200);

        //Recupera el contenido a mostrar
        response.putParameter(HTTPHeaders.CONTENT_TYPE.getHeader(), MIME.TEXT_HTML.getMime());
        response.setContent(htmlController.GETListResponsePage());
    }

    /**
     * Created.
     * Creates a new HTTPResponse for the POST Method with the code 200 OK
     * This will only execute if the post process has worked properly.
     */
    private void crearResponsePOST(String id) {
        response = new HTTPResponse();
        this.crearDefaultHeaders(HTTPResponseStatus.S200);

        //Recupera el contenido a mostrar
        response.putParameter(HTTPHeaders.CONTENT_TYPE.getHeader(), MIME.TEXT_HTML.getMime());
        response.setContent(htmlController.getPostResponsePage(id));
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
     * Creates an error 400 Bad Request HTTResponse
     */
    private void crearResponse400() {
        response = new HTTPResponse();
        this.crearDefaultHeaders(HTTPResponseStatus.S400);
        response.setContent("400 error");
        ;
    }

    /**
     * Implemented.
     * Creates an error 404 Not Found HTTResponse
     */
    private void crearResponse404() {
        response = new HTTPResponse();
        this.crearDefaultHeaders(HTTPResponseStatus.S404);
        response.setContent("404 error");
    }

    /**
     * Implemented.
     * Creates an error 500 Internal Server Error HTTResponse
     */
    private void crearResponse500() {
        response = new HTTPResponse();
        this.crearDefaultHeaders(HTTPResponseStatus.S500);
        response.setContent("500 error");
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

    /**
     * Using the array with all the steps that form a URL to format it so the full URL is a string and not an array of steps.
     *
     * @return Returns and String the is te fully formatted URL with all the steps from the Path array.
     */
    private String getResource() {
        String toRet;
        int tam = request.getResourcePathSize();
        if (tam == 0) {
            toRet = "/";
        } else {
            toRet = request.getResourcePath()[tam - 1];
        }
        return toRet;
    }
}

