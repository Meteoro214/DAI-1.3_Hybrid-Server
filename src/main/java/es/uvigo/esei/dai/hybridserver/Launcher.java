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
import java.io.FileReader;
import java.io.Reader;

/**
 * Implemented.
 * This class starts and Launches the server so it can start to work on localhost.
 */
public class Launcher {

    /**
     * Implemented.
     * Launches the server so it can start its operations
     *
     * @param args just a bunch of arguments
     */
    public static void main(String[] args) {
        HybridServer hybridServer = null;
        switch (args.length) {
            case 0:
                System.out.println("Se usara la configuracion por defecto");
                System.out.println(printConfig(new Configuration()));
                hybridServer = new HybridServer();
                break;
            case 1:
                System.out.println("Procesando la configuracion proporcionada en " + args[0]);
                Configuration config = procesarConfig(args[0]);
                if (config != null) {
                    System.out.println("Se usara la siguiente configuracion");
                    System.out.println(printConfig(config));
                    hybridServer = new HybridServer(config);
                } else {
                    System.out.println("Se ha producido un error al procesar la configuracion, abortando ejecucion");
                }
                break;
            default:
                mensajeError();
                break;
        }
        if (hybridServer != null) {
            System.out.println("Iniciando aplicacion");
            hybridServer.start();
            System.out.println("Finalizando hilo principal");
        }
    }

    /**
     * This functions takes care of parsing the configuration form the xml file so it can be loaded by the launcher.
     *
     * @param file name of the xml configuration file
     * @return Configuration instance or null if something goes ka-boom.
     */
    private static Configuration procesarConfig(String file) {
        XMLConfigurationLoader loader = new XMLConfigurationLoader();
        try {
            Reader reader = new BufferedReader(new FileReader(file));
            return loader.load(reader);
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * This function takes care of printing all the server's current configuration
     *
     * @param conf The server's current configuration
     * @return Formatted String with all the server's configuration info
     */
    private static String printConfig(Configuration conf) {
        StringBuilder sb = new StringBuilder();
        sb.append("numClients= ").append(conf.getNumClients()).append("\n");
        sb.append("port= ").append(conf.getHttpPort()).append("\n");
        sb.append("webService= ").append(conf.getWebServiceURL()).append("\n");
        sb.append("db.url= ").append(conf.getDbURL()).append("\n");
        sb.append("db.user= ").append(conf.getDbUser()).append("\n");
        sb.append("db.password=").append(conf.getDbPassword()).append("\n");
        sb.append("servers=").append("\n");
        for (ServerConfiguration s : conf.getServers()) {
            sb.append("\tServerName= ").append(s.getName()).append("\n");
            sb.append("\t\tHTTPAddress= ").append(s.getHttpAddress()).append("\n");
            sb.append("\t\tNamespace= ").append(s.getNamespace()).append("\n");
            sb.append("\t\tServicio= ").append(s.getService()).append("\n");
            sb.append("\t\tWSDL= ").append(s.getWsdl()).append("\n");
        }
        return sb.toString();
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
 * TODO
 * Carga y validacion de la configuracion
 * Conversion de los XML con XSLT y verificacion con XSD
 * Modificar las paginas de Get List para usar webservices
 * Rehacer las paginas de GetList (el nombre del server en grande el resto entte h3, el page ending tiene un h3)
 */

/**
 * TODO meter aqui chuletas
 * Las DB las dan ellos alli (borrame)
 *
 * Para WebServices hay que lanzar la aplicacion tantas veces como servidores queramos, con las configuraciones correspondientes
 *
 * mvn exec:java -D"exec.args='configuration.xml'"
 * curl -X DELETE url
 * curl -X POST -H cabezera de content type -dcontenido url
 */