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
package es.uvigo.esei.dai.hybridserver.http;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.Reader;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

public class HTTPRequest {

    private HTTPRequestMethod method;
    private final String resourceChain;
    private final String[] resourcePath;
    private final String resourceName;
    private final Map<String, String> resourceParameters;
    private final String HttpVersion;
    private final Map<String, String> headerParameters;
    private String content;
    private int contentLength;

    /**
     * TODO Completar. Cualquier error en el procesado debe lanzar una HTTPParseException
     * <p>
     * Creates and initializes a new HTTPRequest object
     *
     * @param reader
     * @throws IOException        This Exception is thrown if something goes wrong and is not related to the HTTPRequest
     * @throws HTTPParseException This exception is thrown whenever something goes wrong while processing the new request
     */
    public HTTPRequest(Reader reader) throws IOException, HTTPParseException {
        //Estructura de una HTTP REQUEST
        /*
            Metodo Objetivo(Una URL, propiamente es la resourceChain)  version\r\n   (la request-line)
            RequestHeader: Valor\r\n (tantos como toquen)
            \r\n
            Cuerpo (SOLO EN POST, puede contener los resourceParameters)

            version es HTTP/1.1, metodo hay 8 distintos pero usamos 3 :  GET POST DELETE
            dependiendo del metodo la estructura varia un poco (get va sin body y resourceParameters cambian de sitio)
            Los resourceParameters pueden ir en el cuerpo (en post) o en la resourceChain (post o get, separados por el ?)

            el objetivo, o request target,es el path, puede tener distintas formas

            por ejemplo METODO  /dir/index.php?param1=value1&city=Ourense  VERSION
            resourceChain = /dir/index.php?param1=value1
            resourceName = dir/index.php
            resourcePath = {dir,index.php}
            resourceParameters = param1=value1 y city=Ourense
         */

        method = null;
        contentLength = 0;
        content = null;
        resourceParameters = new HashMap<>();
        headerParameters = new HashMap<>();

        try (BufferedReader br = new BufferedReader(reader)) {
            //Parsear la linea de request
            String requestLine = br.readLine();
            if (requestLine == null || requestLine.isEmpty()) throw new HTTPParseException();
            String[] requestParts = requestLine.split(" ");
            if (requestParts.length != 3) throw new HTTPParseException();
            //Parsear el metodo
            switch (requestParts[0]) {
                case "HEAD":
                    this.method = HTTPRequestMethod.HEAD;
                    break;
                case "GET":
                    this.method = HTTPRequestMethod.GET;
                    break;
                case "POST":
                    this.method = HTTPRequestMethod.POST;
                    break;
                case "PUT":
                    this.method = HTTPRequestMethod.PUT;
                    break;
                case "DELETE":
                    this.method = HTTPRequestMethod.DELETE;
                    break;
                case "TRACE":
                    this.method = HTTPRequestMethod.TRACE;
                    break;
                case "OPTIONS":
                    this.method = HTTPRequestMethod.OPTIONS;
                    break;
                case "CONNECT":
                    this.method = HTTPRequestMethod.CONNECT;
                    break;
                default:
                    throw new HTTPParseException();
            }

            //Parsear la resourceChain
            //Puede que haya que hacer mas comprobaciones
            if (requestParts[1].isEmpty()) throw new HTTPParseException();
            this.resourceChain = requestParts[1];

            String[] resourceSplit = resourceChain.substring(1).split("\\?");
            if (resourceSplit.length > 2) throw new HTTPParseException();
            this.resourceName = resourceSplit[0];
            if (resourceSplit.length == 2) {
                //Hay resourceParameters
                String[] params = resourceSplit[1].split("&");
                if (params.length == 0) throw new HTTPParseException();
                for (String param : params) {
                    String[] paramSplit = param.split("=");
                    if (paramSplit.length != 2) throw new HTTPParseException();
                    resourceParameters.put(paramSplit[0], paramSplit[1]);
                }
            }
            // "".split(Char)   devuelve [""]
            if (resourceName.isEmpty()) resourcePath = " ".split(" ");
            else resourcePath = resourceName.split("/");


            //Parsear la version
            if (!requestParts[2].equals(HTTPHeaders.HTTP_1_1.getHeader())) throw new HTTPParseException();
            //se permiten versiones mas modernas??
            this.HttpVersion = requestParts[2];


            //Parsear las request headers (si no esta vacio es request, si esta vacio es separador de body), si es null es malformado
            String headerLine = br.readLine();
            while (headerLine != null && !headerLine.isEmpty()) { //Repite hasta llegar a la linea vacia antes del body o encontrar fin de reader (malformado)
                String[] headerParts = headerLine.split(": ");
                if (headerParts.length != 2) throw new HTTPParseException();
                if (headerParts[0].equals(HTTPHeaders.CONTENT_LENGTH.getHeader())) {
                    if (contentLength != 0) throw new HTTPParseException(); //Aparece varias veces
                    this.contentLength = Integer.parseInt(headerParts[1]);
                    if (contentLength < 0) throw new HTTPParseException();
                }
                //Si esta repetido el header esta mal formado
                if (headerParameters.put(headerParts[0], headerParts[1]) != null) throw new HTTPParseException();

                headerLine = br.readLine();
            }
            if (headerLine == null) throw new HTTPParseException();

            //Parsear cuerpo si existe
            if (contentLength != 0) {
                StringBuilder sb = new StringBuilder();
                String read;
                while ((read = br.readLine()) != null) {
                    sb.append(read);
                }
                this.content = sb.toString();

                if (content.length() != contentLength) throw new HTTPParseException();

                if (method == HTTPRequestMethod.POST && headerParameters.containsKey(HTTPHeaders.CONTENT_TYPE.getHeader())
                        && headerParameters.get(HTTPHeaders.CONTENT_TYPE.getHeader()).equals(MIME.FORM.getMime())) {
                    //Parsear caracteres no alfanumericos
                    //Si aparece un %, es un caracter escapado
                    //los espacios se convierten a +
                    content = URLDecoder.decode(content, StandardCharsets.UTF_8);
                    //GRACIAS STACK OVERFLOW
                    /*                    content = content.replaceAll("\\+"," ");
                    int index = 0;
                    char c;
                    while (index < content.length()) {
                        c = content.charAt(index);
                        if (c == '%') {
                            String toParse = content.substring(index, index + 3);
                            //recupera los 2 caracteres hexadecimales que representan el char escapado
                            int ascii = Integer.parseInt(toParse.substring(1), 16);
                            String parsed = Character.toString(ascii);
                            System.out.println("\n\n\n\n\n"+toParse+"   "+ascii+"    "+parsed);
                            //Si se remplazan todos de golpe puede llegar a intentar reemplazar un % ya reemplazado
                            content = content.substring(0,index) + parsed + content.substring(index+3);
                        }
                        index++;
                    }
  */
                }
                if (method == HTTPRequestMethod.POST) {
                    //Puede haber resourceParameters
                    String[] params = content.split("&");
                    for (String param : params) {
                        String[] paramSplit = param.split("=");
                        if (paramSplit.length != 2) throw new HTTPParseException();
                        resourceParameters.put(paramSplit[0], paramSplit[1]);
                    }
                }
            } else { //No se espera content pero aun queda para leer
                if (br.readLine() != null) throw new HTTPParseException();
            }
        } catch (Exception e) { //Content length existe, pero no es un numero
            if (e instanceof IOException || e instanceof HTTPParseException) throw e;
            else throw new HTTPParseException();
        }
    }

    /**
     * Implemented.
     * Getter that gets the Method of the HTTPRequest (GET, POST or DELETE, rest are not supported)
     *
     * @return Returns the method used on the request
     */
    public HTTPRequestMethod getMethod() {
        return this.method;
    }

    /**
     * Implemented.
     * Getter that gets the full URL with all the parameters
     *
     * @return return the full URL
     */
    public String getResourceChain() {
        return this.resourceChain;
    }

    /**
     * Implemented.
     * Getter that gives you an array with all the URL separated by steps (file in file explorer)
     *
     * @return an array with all the path steps
     */
    public String[] getResourcePath() {
        return this.resourcePath;
    }

    /**
     * Implemented.
     * getter that gives you the URI of the request
     *
     * @return the Request's URI as a String
     */
    public String getResourceName() {
        return this.resourceName;
    }

    /**
     * Implemented.
     * Getter that gives you the full Map or Parameters
     * Will give an empty map if there are no parameters
     *
     * @return Request's Map of parameters or an empty map if there are no parameters
     */
    public Map<String, String> getResourceParameters() {
        return this.resourceParameters;
    }

    /**
     * Implemented.
     * Getter that gives you the current HTTP version used on the request
     *
     * @return Request's HTTP version (normally it will return 1.1)
     */
    public String getHttpVersion() {
        return this.HttpVersion;
    }

    /**
     * Implemented.
     * Getter that gives you the headers of all of the request's parameters
     * Will give an empty map if there are no parameter headers
     *
     * @return Request's Map of Parameter Headers or an empty map if there are no parameter headers
     */
    public Map<String, String> getHeaderParameters() {
        return this.headerParameters;
    }

    /**
     * Implemented.
     * Getter that gives you the Request's content
     * Will give a null value if the Request came with no content attached
     *
     * @return Request's content as a String or a null value if there's no content
     */
    public String getContent() {
        return this.content;
    }

    /**
     * Implemented.
     * Getter that gives you the Request's content length
     * Will give 0 if the request came with no content, meaning there is no content length
     *
     * @return Request's content length as a int or 0 if there's no content
     */
    public int getContentLength() {
        return this.contentLength;
    }

    /**
     * Pre-Implemented.
     * Formats the HTTPRequest as a human-readable text
     *
     * @return this HTTPRequest, as a String
     */
    @Override
    public String toString() {
        final StringBuilder sb = new StringBuilder().append(this.getMethod().name()).append(' ')
                .append(this.getResourceChain()).append(' ').append(this.getHttpVersion()).append("\r\n");

        for (Map.Entry<String, String> param : this.getHeaderParameters().entrySet()) {
            sb.append(param.getKey()).append(": ").append(param.getValue()).append("\r\n");
        }

        if (this.getContentLength() > 0) {
            sb.append("\r\n").append(this.getContent());
        }

        return sb.toString();
    }
}
