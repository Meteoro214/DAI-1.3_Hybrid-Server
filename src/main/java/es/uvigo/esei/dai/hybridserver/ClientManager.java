package es.uvigo.esei.dai.hybridserver;


import es.uvigo.esei.dai.hybridserver.http.HTTPHeaders;
import es.uvigo.esei.dai.hybridserver.http.HTTPResponse;
import es.uvigo.esei.dai.hybridserver.http.HTTPResponseStatus;
import es.uvigo.esei.dai.hybridserver.http.MIME;

import java.io.*;
import java.net.Socket;

/**
 *
 */
public class ClientManager implements Runnable {

    private final Socket socket;
    private static final String DEFAULT_PAGE = "<!DOCTYPE html><html><head><meta charset='UTF-8'>" +
            "<title>Bienvenida</title></head><body>" +
            "<h1>Hybrid Server</h1><br>" +
            "<h2>Grupo 1.3</h2><br>" +
            "<h3>Desarrollado por:<br>" +
            "Daniel Fabián Rodríguez Lorenzo<br>" +
            "Tatiana María Quintas Rodríguez<br>" +
            "</h3></body></html>";

    /**
     *
     * @param socket
     */
    ClientManager(Socket socket) {
        this.socket = socket;
    }

    /**
     *
     */
    @Override
    public void run() { //No funciona porque el socket se cierra al estar en un try catch
        System.out.println("CONEXION ESTABLECIDA");
        // TODO Responder al cliente
        try (Reader reader = new InputStreamReader(socket.getInputStream());
             Writer writer = new OutputStreamWriter(socket.getOutputStream())) {

            //HTTPRequest request = new HTTPRequest(reader);

            //Procesamiento
            //Ejercicio 1: devuelve la misma pagina a toda request
            HTTPResponse response = this.crearDefaultResponse();
            response.print(writer);
            //                  } catch (HTTPParseException e) {
            //                    throw new RuntimeException(e);
        } catch (IOException e) { //del print
            e.printStackTrace();
        }
        System.out.println("FINALIZANDO CONEXION");
    }

    /**
     *
     * @return
     */
    private HTTPResponse crearDefaultResponse() {
        HTTPResponse response = new HTTPResponse();
        response.setStatus(HTTPResponseStatus.S200);
        response.setVersion(HTTPHeaders.HTTP_1_1.getHeader());
        response.setContent(ClientManager.DEFAULT_PAGE);
        response.putParameter(HTTPHeaders.CONTENT_TYPE.getHeader(), MIME.TEXT_HTML.getMime());
        response.putParameter(HTTPHeaders.CONNECTION.getHeader(), "close");
        return response;
    }

}

