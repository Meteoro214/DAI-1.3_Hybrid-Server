package es.uvigo.esei.dai.hybridserver;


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
    private DAO dao;
    private static final String DEFAULT_PAGE = "<!DOCTYPE html><html><head><meta charset='UTF-8'>" +
            "<title>Bienvenida</title></head><body>" +
            "<h1>Hybrid Server</h1><br>" +
            "<h2>Grupo 1.3</h2><br>" +
            "<h3>Desarrollado por:<br>" +
            "Daniel Fabián Rodríguez Lorenzo<br>" +
            "Tatiana María Quintas Rodríguez<br>" +
            "</h3></body></html>";

    /**
     * Implemented.
     *
     * @param socket
     */
    ClientManager(Socket socket, DAO dao) {
        this.socket = socket;
        this.dao = dao;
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
            this.procesarRequest();

            response.print(writer);
            //                  } catch (HTTPParseException e) {
            //                    throw new RuntimeException(e);
        } catch (IOException e) { //del print
            e.printStackTrace();
        }
        System.out.println("FINALIZANDO CONEXION");
    }

    /**
     * Implemented.
     *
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
                this.crearResponseNIMethod();
        }
    }

    /**
     * TODO
     */
    private void GET() {
        crearDefaultResponse();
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
    }

    /**
     * Implemented.
     *
     * @return
     */
    private void crearDefaultResponse() {
        response = new HTTPResponse();
        response.setStatus(HTTPResponseStatus.S200);
        response.setVersion(HTTPHeaders.HTTP_1_1.getHeader());
        response.putParameter(HTTPHeaders.CONTENT_TYPE.getHeader(), MIME.TEXT_HTML.getMime());
        response.putParameter(HTTPHeaders.CONNECTION.getHeader(), "close");
        response.setContent(ClientManager.DEFAULT_PAGE);
    }

    /**
     * Implemented.
     *
     */
    private void crearResponseNIMethod() {
        response = new HTTPResponse();
        response.setStatus(HTTPResponseStatus.S501);
        response.setVersion(HTTPHeaders.HTTP_1_1.getHeader());
        response.putParameter(HTTPHeaders.CONNECTION.getHeader(), "close");
    }
}

