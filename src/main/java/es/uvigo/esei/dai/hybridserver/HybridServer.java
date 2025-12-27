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
import es.uvigo.esei.dai.hybridserver.webservice.HybridServerServiceImpl;
import es.uvigo.esei.dai.hybridserver.webservice.ServiceHandler;
import jakarta.xml.ws.Endpoint;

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
    private boolean stop;
    private Thread serverThread;
    private final ExecutorService executor;
    private final HTMLController htmlController;
    private final XMLController xmlController;
    private final XSDController xsdController;
    private final XSLTController xsltController;
    private final Configuration configuration;
    private Endpoint serviceEndpoint;

    /**
     * Implemented.
     * Initializes a HybridServer instance with the default parameters and connects to the database.
     */
    public HybridServer() {
        this.configuration = new Configuration();
        executor = Executors.newFixedThreadPool(this.configuration.getNumClients());
        ServiceHandler serviceHandler = new ServiceHandler(configuration.getServers());
        htmlController = new HTMLController(this.configuration.getDbURL(), this.configuration.getDbUser(), this.configuration.getDbPassword(),serviceHandler);
        xmlController = new XMLController(this.configuration.getDbURL(), this.configuration.getDbUser(), this.configuration.getDbPassword(),serviceHandler);
        xsdController = new XSDController(this.configuration.getDbURL(), this.configuration.getDbUser(), this.configuration.getDbPassword(),serviceHandler);
        xsltController = new XSLTController(this.configuration.getDbURL(), this.configuration.getDbUser(), this.configuration.getDbPassword(),serviceHandler);
    }

    /**
     * Implemented.
     * Initializes a HybridServer instance with a set of properties (set by user on a file) and connects to the database (added within the parameters)
     *
     * @param properties all the corresponding properties provided by the properties file
     */
    public HybridServer(Properties properties) {
        this.configuration = new Configuration();
        configuration.setHttpPort(Integer.parseInt(properties.getProperty("port")));
        configuration.setNumClients(Integer.parseInt(properties.getProperty("numClients")));
        configuration.setDbURL(properties.getProperty("db.url"));
        configuration.setDbUser(properties.getProperty("db.user"));
        configuration.setDbPassword(properties.getProperty("db.password"));
        executor = Executors.newFixedThreadPool(this.configuration.getNumClients());
        ServiceHandler serviceHandler = new ServiceHandler(configuration.getServers());
        htmlController = new HTMLController(this.configuration.getDbURL(), this.configuration.getDbUser(), this.configuration.getDbPassword(),serviceHandler);
        xmlController = new XMLController(this.configuration.getDbURL(), this.configuration.getDbUser(), this.configuration.getDbPassword(),serviceHandler);
        xsdController = new XSDController(this.configuration.getDbURL(), this.configuration.getDbUser(), this.configuration.getDbPassword(),serviceHandler);
        xsltController = new XSLTController(this.configuration.getDbURL(), this.configuration.getDbUser(), this.configuration.getDbPassword(),serviceHandler);
    }

    /**
     * Implemented Pt2.
     * Initializes a HybridServer instance with a specific Configuration instance.
     * This function calls the default configuration constructor to configure the file.
     *
     * @param configuration The configuration instance we want to use to configure the HybridServer
     */
    public HybridServer(Configuration configuration) {
        this.configuration = configuration;
        executor = Executors.newFixedThreadPool(this.configuration.getNumClients());
        ServiceHandler serviceHandler = new ServiceHandler(configuration.getServers());
        htmlController = new HTMLController(this.configuration.getDbURL(), this.configuration.getDbUser(), this.configuration.getDbPassword(),serviceHandler);
        xmlController = new XMLController(this.configuration.getDbURL(), this.configuration.getDbUser(), this.configuration.getDbPassword(),serviceHandler);
        xsdController = new XSDController(this.configuration.getDbURL(), this.configuration.getDbUser(), this.configuration.getDbPassword(),serviceHandler);
        xsltController = new XSLTController(this.configuration.getDbURL(), this.configuration.getDbUser(), this.configuration.getDbPassword(),serviceHandler);
    }

    /**
     * Pre-Implemented.
     * Gives you the default service port
     *
     * @return service port
     */
    public int getPort() {
        return configuration.getHttpPort();
    }

    /**
     * Pre-Implemented & Modified.
     * Starts the root thread (server Thread)
     */
    public void start() {
        this.serverThread = new Thread() {
            @Override
            public void run() {
                try (final ServerSocket serverSocket = new ServerSocket(getPort())) {
                    while (true) {
                        Socket socket = serverSocket.accept();
                        //No se hace un try con resources para no cerrar mientras el hilo lo esta procesando
                        if (stop) break;
                        else {
                            ServiceThread client = new ServiceThread(socket, htmlController,
                                    xmlController, xsdController, xsltController);
                            executor.execute(client);
                        }
                    }
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        };

        //Publish & store WebService
        String url;
        if ((url = configuration.getWebServiceURL()) != null) {
            serviceEndpoint = Endpoint.publish(url,
                    new HybridServerServiceImpl(this.configuration.getDbURL(),
                            this.configuration.getDbUser(), this.configuration.getDbPassword()));
            serviceEndpoint.setExecutor(executor);
        }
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

        try (Socket socket = new Socket("localhost", getPort())) {
            // Esta conexión se hace, simplemente, para "despertar" el hilo servidor
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        try {
            this.serverThread.join();
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }

        //Stop WebService
        if (this.serviceEndpoint != null) {
            this.serviceEndpoint.stop();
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