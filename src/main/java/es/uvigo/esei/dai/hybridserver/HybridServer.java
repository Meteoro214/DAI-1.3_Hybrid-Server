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

import es.uvigo.esei.dai.hybridserver.controller.*;

import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Properties;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * This class represents the server itself and its core functionalities (setting up, starting, shutting down)
 * Implemented.
 */
public class HybridServer implements AutoCloseable {
    private int SERVICE_PORT;
    private boolean stop;
    private Thread serverThread;
    private ExecutorService executor;
    private HTMLController htmlController;
    private XMLController xmlController;
    private XSDController xsdController;
    private XSLTController xsltController;

    /**
     * Implemented.
     * Initializes a HybridServer instance with the default parameters and connects to the database.
     */
    public HybridServer() {
        this.configurar(new Configuration());

        //metodo configurar que reciba un archivo de Configuracion
    }

    /**
     * Implemented.
     * Initializes a HybridServer instance with a set of properties (set by user on a file) and connects to the database (added within the parameters)
     *
     * @param properties all the corresponding properties provided by the properties file
     */
    public HybridServer(Properties properties) {
        this.configurar(Integer.parseInt(properties.getProperty("port")),
                Integer.parseInt(properties.getProperty("numClients")),
                properties.getProperty("db.url"),
                properties.getProperty("db.user"),
                properties.getProperty("db.password"));

    }

    /**
     * Implemented Pt2.
     * Initializes a HybridServer instance with a specific Configuration instance.
     * This function calls the default configuration constructor to configure the file.
     *
     * @param configuration The configuration instance we want to use to configure the HybridServer
     * TODO implement
     */
    public HybridServer(Configuration configuration) {
        this();
    }

    /**
     * Created Pt2.
     * Configures the HybridServer.
     */
    private void configurar(int port, int numClients, String url, String user, String pass) {
        this.configurarServer(port, numClients);
        this.configurarControllers(url, user, pass);
    }

    /**
     * Configures the Hybrid server with the info from a Configuration tem
     * TODO Implement
     */
    private void configurar(Configuration conf){

    }

    /**
     * Created.
     * Configures the port and number of clients allowed access simultaneously
     */
    private void configurarServer(int port, int numClients) {
        this.SERVICE_PORT = port;
        executor = Executors.newFixedThreadPool(numClients);
    }

    /**
     * Created Pt2.
     * Configures the controllers
     */
    private void configurarControllers(String url, String user, String pass) {
        htmlController = new HTMLController(url, user, pass);
        xmlController = new XMLController(url, user, pass);
        xsdController = new XSDController(url, user, pass);
        xsltController = new XSLTController(url, user, pass);
    }

    /**
     * Pre-Implemented.
     * Gives you the default service port
     *
     * @return service port
     */
    public int getPort() {
        return SERVICE_PORT;
    }

    /**
     * Pre-Implemented & Modified.
     * Starts the root thread (server Thread)
     */
    public void start() {
        this.serverThread = new Thread() {
            @Override
            public void run() {
                try (final ServerSocket serverSocket = new ServerSocket(SERVICE_PORT)) {
                    while (true) {
                        Socket socket = serverSocket.accept();
                        //No se hace un try con resources para no cerrar mientras el hilo lo esta procesando
                        if (stop) break;
                        else {
                            ServiceThread client = new ServiceThread(socket, htmlController,xmlController,xsdController,xsltController);
                            executor.execute(client);
                        }
                    }
                } catch (IOException e) {
                    e.printStackTrace();
                }

            }
        };

        this.stop = false;
        this.serverThread.start();
    }

    /**
     * Pre-Implemented & Modified.
     * Closes the server thread, joining all the service threads onto to main one before shutting everything down
     *
     * @throws RuntimeException If something goes wrong before it goes kaput we go kaboom
     */
    @Override
    public void close() {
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

        // Equivalente a .join sobre los hilos del Executor
        this.shutdownExecutor();

        this.serverThread = null;
    }

    /**
     * Created.
     * This function stops the Executor so it does not create any more Client Threads
     *
     */
    private void shutdownExecutor() {
        //El metodo equivale a un join

        this.executor.shutdownNow(); // Impide que se ejecuten nuevas tareas

        try {
            // Espera un tiempo a que las tareas existentes acaben
            this.executor.awaitTermination(Long.MAX_VALUE, TimeUnit.DAYS);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }
}