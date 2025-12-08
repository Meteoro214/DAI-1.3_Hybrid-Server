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

import java.io.FileInputStream;
import java.util.Properties;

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

    /** Anotaciones
     *  el XML conf loader devuelve objeto configuration
     * server configuration es la configuracion de acceso a webservice, server 1 tiene sercerconf del resto
     *     //mantener el constructor de properties pero no se va a usar
     *     //en launcher el parametro siempre sera xml
     *     //se añaden 3 tablas nuevas, casi iguales, xslt tendra un XSD asociado (no como fk)
     *     //suponemos que el xslt devuelve siempre html
     *
     *     // el xchema al cargar configuracion y validar que sea externo
     *
     *
     *     //En launcher se usa el confloader para cargr la config
     *     //clase config es la confg
     *
     *     //printear la config a partir del obvjeto
     * */

    /**
     * Implemented.
     * Launches the server so it can start its operations
     *
     * @param args just a bunch of arguments
     */
    public static void main(String[] args) {
        boolean error = false;
        HybridServer hybridServer;
        //>TODO
        switch (args.length) {
            case 0:
                System.out.println("Se usara la configuracion por defecto");
                Configuration conf = new Configuration();
                System.out.println(printConfig(conf));
/*                System.out.println("numClients=50\n" +
                        "port=8888\n" +
                        "db.url=jdbc:mysql://localhost:3306/hstestdb\n" +
                        "db.user=hsdb\n" +
                        "db.password=hsdbpass\n");*/
                hybridServer = new HybridServer(conf);
                break;
            case 1:
                System.out.println("Procesando la configuracion proporcionada en " + args[0]);
                Properties prop = procesarProperties(args[0]);
                if (prop != null) {
                    System.out.println("Configuracion aceptada");
                    for (String key : prop.stringPropertyNames()) {
                        System.out.println(key + "=" + prop.getProperty(key));
                    }
                    hybridServer = new HybridServer(prop);
                } else {
                    hybridServer = null;
                    error = true;
                    System.out.println("Se ha producido un error al procesar la configuracion, abortando ejecucion");
                }
                break;
            default:
                hybridServer = null;
                mensajeError();
                error = true;
                break;
        }
        if (!error) {
            System.out.println("Iniciando aplicacion");
            hybridServer.start();
            System.out.println("Finalizando hilo principal");
        }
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