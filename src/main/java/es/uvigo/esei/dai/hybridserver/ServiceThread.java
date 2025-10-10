package es.uvigo.esei.dai.hybridserver;


import es.uvigo.esei.dai.hybridserver.controller.*;
import es.uvigo.esei.dai.hybridserver.http.*;

import java.io.*;
import java.net.Socket;

/**
 * TODO Document
 * Created.
 */
public class ServiceThread implements Runnable {

    private final Socket socket;
    private HTTPRequest request;
    private HTTPResponse response;
    private HTMLController htmlController;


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
     * TODO (I'll do this one once it's implemented) It is now implemented
     *
     * @throws RuntimeException If something goes wrong before it goes kaput we go kaboom
     */
    @Override
    public void run() {
        System.out.println("CONEXION ESTABLECIDA");
        try (Reader reader = new InputStreamReader(socket.getInputStream());
             Writer writer = new OutputStreamWriter(socket.getOutputStream())) {

            request = new HTTPRequest(reader);

            //Procesamiento
            this.procesarRequest();
            //Enviar request
            response.print(writer);
        } catch (HTTPParseException e) {
            throw new RuntimeException(e);
        } catch (IOException e) { //del print
            e.printStackTrace();
        } finally {
            try {
                socket.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        System.out.println("FINALIZANDO CONEXION");
    }

    /**
     * Created.
     * After getting a request, this function gets the method used and sends it to the
     * corresponding functions to fulfill that request.
     */
    private void procesarRequest() {
        try {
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
                    this.crearResponse501(); //TODO deprecated
            }
        } catch (InternalServerErrorException e) {
            this.crearResponse500();
        }
    }

    /**
     * TODO esta incompleto  TODO ESTA HECHO
     * tus muertos
     */
    private void GET() {
        switch (getResource()) {
            case "/":
                crearResponseDefault();
                break;
            case "html":
                boolean list = request.getResourceParameters().isEmpty();
                if (list){
                    crearResponseGETList();
                }else{
                    String uuid = request.getResourceParameters().get("uuid");
                    if (uuid == null){
                        crearResponse400();
                    } else{
                        String content = htmlController.GET(uuid);
                        if (content == null){
                            crearResponse404();
                        } else{
                        crearResponseGET(content);}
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
     * TODO doc (no hay respuesta default)
     * Creates the corresponding response for the POST Method
     *      The corresponding result if the resource is an html
     *      400 (bad response) error code if it's a XML
     * @throws InternalServerErrorException In case something goes wrong
     */
    private void POST() throws InternalServerErrorException {
        switch (getResource()) {
            case "html":
                String id = htmlController.POST(request.getContent());
                crearResponsePOST(id);
                break;
            case "xml":
            default:
                this.crearResponse400();
                break;
        }
    }

    /**
     * TODO
     * Creates the corresponding responses to the DELETE Method
     * If something fails it will create the HTTP 400 response (TODO que es lo que falla?)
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
     * TODO DOCUMENT
     */
    private void crearResponseDELETE(String id) {
        response = new HTTPResponse();
        this.crearDefaultHeaders(HTTPResponseStatus.S200);

        //Recupera el contenido a mostrar
        response.putParameter(HTTPHeaders.CONTENT_TYPE.getHeader(), MIME.TEXT_HTML.getMime());
        response.setContent(htmlController.getDeleteResponsePage(id));

    }

    private void crearResponseGET(String content) {
        response = new HTTPResponse();
        this.crearDefaultHeaders(HTTPResponseStatus.S200);

        //Recupera el contenido a mostrar
        response.putParameter(HTTPHeaders.CONTENT_TYPE.getHeader(), MIME.TEXT_HTML.getMime());
        response.setContent(content);

    }

    private void crearResponseGETList() {
        this.crearDefaultHeaders(HTTPResponseStatus.S200);

        //Recupera el contenido a mostrar
        response.putParameter(HTTPHeaders.CONTENT_TYPE.getHeader(), MIME.TEXT_HTML.getMime());
        response.setContent(htmlController.GETList());
    }
    /**
     * Created.
     * Creates a new HTTPResponse for the POST Method with the code 200 OK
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
    }

    /**
     * Implemented.
     * Creates an error 404 Not Found HTTResponse
     */
    private void crearResponse404() {
        response = new HTTPResponse();
        this.crearDefaultHeaders(HTTPResponseStatus.S404);
    }

    /**
     * Implemented.
     * Creates an error 500 Internal Server Error HTTResponse
     */
    private void crearResponse500() {
        response = new HTTPResponse();
        this.crearDefaultHeaders(HTTPResponseStatus.S500);
    }

    /**
     * Implemented.
     * TODO posiblemente deprecar
     * TODO DEPRECAR ERRORES NO INDICADOS
     * Creates an error 501 Not Implemented HTTResponse
     * @deprecated
     */
    private void crearResponse501() {
        response = new HTTPResponse();
        this.crearDefaultHeaders(HTTPResponseStatus.S501);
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
            toRet = request.getResourcePath()[tam];
        }
        return toRet;
    }
}

