/**
 * HybridServer
 * Copyright (C) 2025 Miguel Reboiro-Jato
 * <p>
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 * <p>
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 * <p>
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>.
 */
package es.uvigo.esei.dai.hybridserver;

import es.uvigo.esei.dai.hybridserver.http.*;

import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Map;
import java.util.Properties;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class HybridServer implements AutoCloseable {
    private static final int SERVICE_PORT = 8888;
    private Thread serverThread;
    private boolean stop;
    private static final String DEFAULT_PAGE = "<!DOCTYPE html><html><head><meta charset='UTF-8'>"+
            "<title>Bienvenida</title></head><body>"+
            "<h1>Hybrid Server</h1><br>"+
            "<h2>Grupo 1.3</h2><br>"+
            "<h3>Desarrollado por:<br>"+
            "Daniel Fabián Rodríguez Lorenzo<br>"+
            "Tatiana María Quintas Rodríguez<br>"+
            "</h3></body></html>";

    /**
     * TODO Inicializar con los parámetros por defecto
     */
    public HybridServer() {
        // TODO Inicializar con los parámetros por defecto
    }

    /**
     * TODO Inicializar con la base de datos en memoria conteniendo "pages"
     *
     * @param pages
     */
    public HybridServer(Map<String, String> pages) {
        // TODO Inicializar con la base de datos en memoria conteniendo "pages"
    }

    /**
     * TODO Inicializar con los parámetros recibidos
     *
     * @param properties
     */
    public HybridServer(Properties properties) {
        // TODO Inicializar con los parámetros recibidos
    }

    /**
     * Pre-Implemented.
     *
     * @return
     */
    public int getPort() {
        return SERVICE_PORT;
    }

    /**
     * TODO
     */
    public void start() {
        this.serverThread = new Thread() {
            @Override
            public void run() {
                System.out.println("Iniciando hilo servidor");
                try (final ServerSocket serverSocket = new ServerSocket(SERVICE_PORT)) {
                    //  ExecutorService executor = Executors.newFixedThreadPool(50);
                    while (true) {
                        try (Socket socket = serverSocket.accept()) {
                            if (stop) break;
/*              else {
                ClientManager client = new ClientManager(socket);
                executor.submit(client);
              }*/
                            System.out.println("CONEXION ESTABLECIDA");
                            // TODO Responder al cliente
                            try (Reader reader = new InputStreamReader(socket.getInputStream());
                                 Writer writer = new OutputStreamWriter(socket.getOutputStream())) {
                                //  HTTPRequest request = new HTTPRequest(reader);
                                HTTPResponse response = new HTTPResponse();
                                //Procesamiento
                                //Ejercicio 1: devuelve la misma pagina a toda request
                                response.setStatus(HTTPResponseStatus.S200);
                                response.setVersion(HTTPHeaders.HTTP_1_1.getHeader());
                                response.setContent(DEFAULT_PAGE);
                                response.putParameter(HTTPHeaders.CONTENT_TYPE.getHeader(),MIME.TEXT_HTML.getMime());
                                response.putParameter(HTTPHeaders.CONTENT_LENGTH.getHeader(),Integer.toString(DEFAULT_PAGE.length()));
                                response.putParameter(HTTPHeaders.CONNECTION.getHeader(),"close");
                                response.print(writer);

                                //igual hace falta el close conection
                            //} catch (HTTPParseException e) {
                              //  e.printStackTrace();
                            }
                            System.out.println("FINALIZANDO CONEXION");
                        }
                    }
                } catch (IOException e) {
                    e.printStackTrace();
                }
                System.out.println("Finalizando hilo servidor");
            }
        };

        this.stop = false;
        this.serverThread.start();
    }

    /**
     * Pre-Implemented.
     *
     */
    @Override
    public void close() {
        // TODO Si es necesario, añadir el código para liberar otros recursos.
        this.stop = true;

        try (Socket socket = new Socket("localhost", SERVICE_PORT)) {
            // Esta conexión se hace, simplemente, para "despertar" el hilo servidor
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        try {
            this.serverThread.join();
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }

        this.serverThread = null;
    }
}
