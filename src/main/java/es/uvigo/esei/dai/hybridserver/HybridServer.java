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

import es.uvigo.esei.dai.hybridserver.dao.*;
import es.uvigo.esei.dai.hybridserver.http.*;

import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Map;
import java.util.Properties;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.stream.Stream;

import static java.util.stream.Collectors.toMap;

public class HybridServer implements AutoCloseable {
    private int SERVICE_PORT;
    private Thread serverThread;
    private boolean stop;
    private ExecutorService executor;
    private DAO dao; //TODO controller
//<Tener una clase HTML controller y por debajo la HTML DAO
//Habra 1 para cada recurso

    /**
     * TODO Inicializar con los parámetros por defecto
     * Initializes a HybridServer instance with the default parameters
     */
    public HybridServer() {
       /* TODO cuando funcione la db descomentar
          this.configurar(8888,50);
        //TODO Usar parametros de DB con el dao
        ("db.url", "jdbc:mysql://localhost:3306/hstestdb");
        ("db.user", "hsdb");
        ("db.password", "hsdbpass");

       */

        //TODO en cuanto funcione la DB este constructor TIENE que trabajar con DB
        //Crea un mapa en memoria
        this(Stream.of(new String[][]{
                // { "uuid", "texto contenido por la página" }
                {"6df1047e-cf19-4a83-8cf3-38f5e53f7725", "This is the html page 6df1047e-cf19-4a83-8cf3-38f5e53f7725."},
                {"79e01232-5ea4-41c8-9331-1c1880a1d3c2", "This is the html page 79e01232-5ea4-41c8-9331-1c1880a1d3c2."},
                {"a35b6c5e-22d6-4707-98b4-462482e26c9e", "This is the html page a35b6c5e-22d6-4707-98b4-462482e26c9e."},
                {"3aff2f9c-0c7f-4630-99ad-27a0cf1af137", "This is the html page 3aff2f9c-0c7f-4630-99ad-27a0cf1af137."},
                {"77ec1d68-84e1-40f4-be8e-066e02f4e373", "This is the html page 77ec1d68-84e1-40f4-be8e-066e02f4e373."},
                {"8f824126-0bd1-4074-b88e-c0b59d3e67a3", "This is the html page 8f824126-0bd1-4074-b88e-c0b59d3e67a3."},
                {"c6c80c75-b335-4f68-b7a7-59434413ce6c", "This is the html page c6c80c75-b335-4f68-b7a7-59434413ce6c."},
                {"f959ecb3-6382-4ae5-9325-8fcbc068e446", "This is the html page f959ecb3-6382-4ae5-9325-8fcbc068e446."},
                {"2471caa8-e8df-44d6-94f2-7752a74f6819", "This is the html page 2471caa8-e8df-44d6-94f2-7752a74f6819."},
                {"fa0979ca-2734-41f7-84c5-e40e0886e408", "This is the html page fa0979ca-2734-41f7-84c5-e40e0886e408."}}).collect(toMap(entry -> entry[0], entry -> entry[1])));
    }

    /**
     * Implemented.
     * Initializes a HybridServer instance with a set of pages (set by user) so the user can go through them
     * @param pages a map with all the server's available pages
     */
    public HybridServer(Map<String, String> pages) {
        this.configurar(8888,50);
        dao = new MapDAO(pages);
    }

    /**
     * TODO Inicializar con los parámetros recibidos
     *
     * @param properties
     */
    public HybridServer(Properties properties) {
       this.configurar(Integer.parseInt(properties.getProperty("service.port")),Integer.parseInt(properties.getProperty("numClients")));
        //TODO Usar parametros de DB con el dao
    }

    /**
     * Created.
     *
     */
    private void configurar(int port,int numClients){
        this.SERVICE_PORT = port;
        executor = Executors.newFixedThreadPool(numClients);
    }

    /**
     * Pre-Implemented.
     *
     * @return service port
     */
    public int getPort() {
        return SERVICE_PORT;
    }

    /**
     * Pre-Implemented & Modified.
     *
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
                                ClientManager client = new ClientManager(socket,dao);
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
     *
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
     *  Created.
     *  This function stops the Executor so it does not create any more Client Threads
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