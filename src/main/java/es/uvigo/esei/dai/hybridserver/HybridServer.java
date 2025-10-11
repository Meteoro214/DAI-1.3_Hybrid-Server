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
import java.util.Map;
import java.util.Properties;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * TODO document how in the fuck do i document this
 * Implemented.
 */
public class HybridServer implements AutoCloseable {
    private int SERVICE_PORT;
    private boolean stop;
    private Thread serverThread;
    private ExecutorService executor;
    private final HTMLController htmlController;

    /**
     * Implemented.
     * Initializes a HybridServer instance with the default parameters and connects to the database.
     */
    public HybridServer() {
        this.configurar(8888, 50);
        htmlController = new HTMLController("jdbc:mysql://localhost:3306/hstestdb", "hsdb", "hsdbpass");
    }

    /**
     * Implemented.
     * Initializes a HybridServer instance with a set of pages (set by user) so the user can go through them
     *
     * @param pages a map with all the server's available pages
     */
    public HybridServer(Map<String, String> pages) {
        this.configurar(8888, 50);
        htmlController = new HTMLController(pages);
    }

    /**
     * Implemented.
     * Initializes a HybridServer instance with a set of properties (set by user on a file) and connects to the database (added within the parameters)
     *
     * @param properties all the corresponding properties provided by the properties file
     */
    public HybridServer(Properties properties) {
        this.configurar(Integer.parseInt(properties.getProperty("service.port")), Integer.parseInt(properties.getProperty("numClients")));
        htmlController = new HTMLController(properties.getProperty("db.url"), properties.getProperty("db.user"), properties.getProperty("db.password"));
    }

    /**
     * Created.
     * Configures the port and number of clients allowed access simultaneously
     */
    private void configurar(int port, int numClients) {
        this.SERVICE_PORT = port;
        executor = Executors.newFixedThreadPool(numClients);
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
                System.out.println("Iniciando hilo servidor");
                try (final ServerSocket serverSocket = new ServerSocket(SERVICE_PORT)) {
                    while (true) {
                        Socket socket = serverSocket.accept();
                        //No se hace un try con resources para no cerrar mientras el hilo lo esta procesando
                        if (stop) break;
                        else {
                            ServiceThread client = new ServiceThread(socket, htmlController);
                            executor.submit(client);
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