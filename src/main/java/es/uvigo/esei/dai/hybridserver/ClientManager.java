package es.uvigo.esei.dai.hybridserver;


import es.uvigo.esei.dai.hybridserver.controller.ResourceController;
import es.uvigo.esei.dai.hybridserver.dao.DAO;
import es.uvigo.esei.dai.hybridserver.http.*;

import java.io.*;
import java.net.Socket;

/**
 *
 */
public class ClientManager implements Runnable {

    private final Socket socket;
    private HTTPRequest request;
    private HTTPResponse response;
    private ResourceController controller;
    private static final String DEFAULT_PAGE = "<!DOCTYPE html><html><head><meta charset='UTF-8'>" +
            "<title>Bienvenida</title></head><body>" +
            "<h1>Hybrid Server</h1><br>" +
            "<h2>Grupo 1.3</h2><br>" +
            "<h3>Desarrollado por:<br>" +
            "Daniel Fabián Rodríguez Lorenzo<br>" +
            "Tatiana María Quintas Rodríguez<br>" +
            "</h3></body></html>";
    private static final String DELETE_PAGE_START = "<!DOCTYPE html><html><head><meta charset='UTF-8'>" +
            "<title>Delete</title></head><body>" +
            "<h3>Se ha borrado la pagina con ID: "; // + id
    private static final String DELETE_PAGE_ENDING = "</h3></body></html>";


    /**
     * Implemented.
     * Constructor that initialices an Instace of ClientManager
     * 
     * @param socket a client's socket
     * @param DAO Data Access Object
     */
    ClientManager(Socket socket, ResourceController controller) {
        this.socket = socket;
        this.controller = controller;
    }

    /**
     * TODO
     */
    @Override
    public void run() { //No funciona porque el socket se cierra al estar en un try catch
        System.out.println("CONEXION ESTABLECIDA");
        try (Reader reader = new InputStreamReader(socket.getInputStream());
             Writer writer = new OutputStreamWriter(socket.getOutputStream())) {

            // request = new HTTPRequest(reader);

            //Procesamiento
           // this.procesarRequest();
            this.crearResponseDefault();
            response.print(writer);
            //                  } catch (HTTPParseException e) {
            //                    throw new RuntimeException(e);
        } catch (IOException e) { //del print
            e.printStackTrace();
        }finally {
            try { //provisional
                socket.close();
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
        System.out.println("FINALIZANDO CONEXION");
    }

    /**
     * Implemented.
     * After getting a request, tthis function gets the method used and sends it to the
     * coresponding functions to fulfill that request.
     */
    private void procesarRequest() {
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
                this.crearResponseNIM();
        }
    }

    /**
     * TODO
     */
    private void GET() {
        crearResponseDefault();
    }

    /**
     * TODO
     */
    private void POST() {
    }

    /**
     * TODO
     */
    private void DELETE() {
        switch (getResource()) {
            case "html":
                break;
                //un case para si accede a la raiz?
            case "xml":
            default:
                this.crearResponseBR();
                break;
        }
    }

    /**
     * Implemented.
     * Creates a default HTTPResponse 
     */
    private void crearResponseDefault() {
        response = new HTTPResponse();
        response.putParameter(HTTPHeaders.CONNECTION.getHeader(), "close");
        response.setVersion(HTTPHeaders.HTTP_1_1.getHeader());
        
        response.setStatus(HTTPResponseStatus.S200);
        
        response.putParameter(HTTPHeaders.CONTENT_TYPE.getHeader(), MIME.TEXT_HTML.getMime());
        response.setContent(ClientManager.DEFAULT_PAGE);
    }

    /**
     * Implemented.
     * Creates an error 400 HTTPResponse
     *
     */
    private void crearResponseBR() {
        response = new HTTPResponse();
        response.setVersion(HTTPHeaders.HTTP_1_1.getHeader());
        response.putParameter(HTTPHeaders.CONNECTION.getHeader(), "close");
    
        response.setStatus(HTTPResponseStatus.S400);
    }

    /**
     * Implemented.
     * Creates an error 501 HTTResponse
     *
     */
    private void crearResponseNIM() {
        response = new HTTPResponse();
        response.setVersion(HTTPHeaders.HTTP_1_1.getHeader());
        response.putParameter(HTTPHeaders.CONNECTION.getHeader(), "close");

        response.setStatus(HTTPResponseStatus.S501);
    }

    /**
     * Using the array with all teh steps that form an URL to format it so the full URL is a string and not an array of steps.
     * 
     * @return Returns and String the is te fully formatted URL with all the steps from the Path array.
     */
    private String getResource(){
        String toRet;
        int tam =request.getResourcePathSize();
        if(tam==0){
            toRet = "/";
        }else{
            toRet = request.getResourcePath()[tam];
        }
        return toRet;
    }
}

