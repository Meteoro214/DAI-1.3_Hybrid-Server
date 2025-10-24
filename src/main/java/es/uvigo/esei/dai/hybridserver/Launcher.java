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

import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.Properties;

/**
 * Implemented.
 */
public class Launcher {

    /**
     * Implemented.
     * Launches the server so it can start its operations
     *
     * @param args just a bunch of arguments
     */
    public static void main(String[] args) {
        switch (args.length) {
            case 0:
                System.out.println("Se usara la configuracion por defecto");
                lanzarPorDefecto();
                break;
            case 1:
                System.out.println("Procesando la configuracion proporcionada en " + args[0]);
                Properties prop = procesarProperties(args[0]);
                if (prop != null) {
                    System.out.println("Configuracion aceptada");
                    lanzarConConfiguracion(prop);
                } else {
                    System.out.println("Se ha producido un error al procesar la configuracion, abortando ejecucion");
                }
                break;
            default:
                mensajeError();
                break;
        }
    }

    /**
     * Created.
     * Starts the server with its default settings, listening in case the keyword "quit" is used
     * If the keyword is used the server halts it's operation
     * The server will also halt its operations if an exception occurs/gets thrown
     */
    private static void lanzarPorDefecto() {
        System.out.println("Configuracion por defecto: ");
        System.out.println("numClients=50\n" +
                "port=8888\n" +
                "db.url=jdbc:mysql://localhost:3306/hstestdb\n" +
                "db.user=hsdb\n" +
                "db.password=hsdbpass\n");
        System.out.println("Iniciando aplicacion");
        try (HybridServer hybridServer = new HybridServer()) {
            hybridServer.start();
            //cerrar el teclado, que no se bloquee
            BufferedReader teclado = new BufferedReader(new InputStreamReader(System.in));
            while (!teclado.readLine().equalsIgnoreCase("quit")) ;
        } catch (IOException e) {
            System.err.println("Se ha producido un error de IO:");
            e.printStackTrace();
        }
        System.out.println("Finalizando hilo principal");
    }

    /**
     * Created.
     * Starts the server with non-default settings, listening in case the keyword "quit" is used
     * If the keyword is used the server halts it's operation
     * The server will also halt its operations if an exception occurs/gets throwns
     */
    private static void lanzarConConfiguracion(Properties prop) {
        System.out.println("Configuracion a usar: ");
        for (String key : prop.stringPropertyNames()) {
            System.out.println(key + "=" + prop.getProperty(key));
        }
        System.out.println("Iniciando aplicacion, escribir quit para detener el servidor");
        try (HybridServer hybridServer = new HybridServer(prop)) {
            hybridServer.start();
            BufferedReader teclado = new BufferedReader(new InputStreamReader(System.in));
            while (!teclado.readLine().equalsIgnoreCase("quit")) ;
        } catch (IOException e) {
            System.err.println("Se ha producido un error de IO:");
            e.printStackTrace();
        }
        System.out.println("Finalizando aplicacion");
    }

    /**
     * Created.
     * Precesses all the properties in the case the server is started with non-default settings
     *
     * @return Returns a set of properties formated for its use
     */
    private static Properties procesarProperties(String path) {
        Properties toRet = new Properties();
        try {
            toRet.load(new FileInputStream(path));
            String[] expectedParams = new String[]{"numClients", "port", "db.url", "db.user", "db.password"};
            int expected = expectedParams.length;
            int i = 0;
            while (toRet != null && i < expected) {
                if (!toRet.containsKey(expectedParams[i])) { //faltan parametros
                    toRet = null;
                }
                i++;
            }
        } catch (Exception e) {
            // Fallo al cargar, indica a main() que cargue parametros por defecto
            toRet = null;
        }
        return toRet;
    }

    /**
     * Created.
     * Custom error message that will show in case you start the server with more parameters than expected.
     */
    private static void mensajeError() {
        System.err.println("El Launcher debe lanzarse con 0-1 parametros");
        System.err.println("Sin parametros se lanzara el HybridServer con la configuracion por defecto");
        System.err.println("1 parametro lanzara el HybridServer con la configuracion indicada");
        System.err.println("El parametro pasado debe ser un archivo con la configuracion");
    }
}



/**
 * TODO ARREGLAR
 * [-0.25] Existen flujos sin cerrar en Launcher.
 * [-0.25] La generación de la respuesta en memoria en HTTPResponse para después ser escrita en el flujo de salida es innecesaria e ineficiente.
 * [-0.1] El hilo main se bloquea innecesariamente.
 * */