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
     * TODO
     * Hacer scripts SQL por facilidad
     * Carga y validacion de la configuracion
     * Conversion de los XML con XSLT y verificacion con XSD
     * WebServices
     * Modificar las paginas de Get para usar webservices
     * Pasar el ServiceHandler a los controllers
     */

    /**
     * TODO meter aqui chuletas
     */
        /*
    CREATE DATABASE IF NOT EXISTS hstestdb;
USE hstestdb;
CREATE TABLE HTML
(uuid CHAR(36) NOT NULL,
content TEXT NOT NULL,
PRIMARY KEY(uuid));


Crear el usuario
hsdb
hsdbpass (al meterla se ponen **** mas de la cuenta)
darle todos los permisos a lo bruto y limite de peticiones enormes

curl -X DELETE url
curl -X POST -H cabezera de content type -dcontenido url
mvn exec:java -D"exec.args='config.props'"
*/

//con los services pueden dar 3 resultados : encontrado, no encontrado, fallo de conexion
//donde se gestione el tal comprueba si tiene el uuid, si no l otiene pregunta al resto de servidores
//es como que se lo sirve al server que pregunta, ahora el server es cliente
//thread pide lo que haga falta, para levantar la pagina de gets igual lo pasa al controllador para montar la pagina

//en la pizarra explica que el service se llama desde el controller
//la lista de serverconfiguration se le pasa al controladsorr


//Controlador cuando le hacen un get, primero comprueba en local y si no comprueba en todos los services
//los services se crean en el propio metodo por si se caen
//modificar en el Controller base los metodos que tiene, los actuales son sobre la propia dao se pasan a private y los public comprueban si existen y si no llaman services

//se le pasa la configuracion de los servers para levantarlo
//en el hybrid server se publican todos los servici
//
//
//
//
//
//
//Configurar el publish para que el service no tenga el nombre por defecto
//
//
//HAY QUE LANZAR DISTINTOS CON DISTINTAS CONFIGS
//hay 1 configuracion por servidor y cada server es una clase nueva
//
//<!-- Dar un warning si esta mal el service o el namespace?-->
// os necesarios en el executor ya existente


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
                Configuration conf = new Configuration();
                System.out.println(printConfig(conf));
                hybridServer = new HybridServer(conf);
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
     * TODO DOC
     *
     * @param file
     * @return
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