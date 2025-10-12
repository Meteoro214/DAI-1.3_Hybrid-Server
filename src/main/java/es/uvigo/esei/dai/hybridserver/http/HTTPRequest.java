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
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * TODO check if there's anything else to do before deleting it
 * This class controls everything related to HTTPRequest generation and formatting
 */
public class HTTPRequest {

    private HTTPRequestMethod method;
    private String resourceChain;
    private String[] resourcePath;
    private String resourceName;
    private String HttpVersion;
    private final Map<String, String> resourceParameters;
    private final Map<String, String> headerParameters;
    private String content;
    private int contentLength;

    /**
     * TODO fix
     * Implemented.
     * Creates and initializes a new HTTPRequest object
     *
     * @param reader The reader from which to read the request.
     * @throws IOException        This Exception is thrown if something goes wrong and is not related to the HTTPRequest
     * @throws HTTPParseException This exception is thrown whenever something goes wrong while processing the new request
     */
    public HTTPRequest(Reader reader) throws IOException, HTTPParseException {
        //Estructura de un HTTP REQUEST
        /*
            Metodo Objetivo(Una URL, propiamente es la resourceChain)  version\r\n   (la request-line)
            RequestHeader: Valor\r\n (tantos como toquen)
            \r\n
            Cuerpo (SOLO EN POST, puede contener los resourceParameters)
        */
        /*
           version es HTTP/1.1, metodo hay 8 distintos, pero usamos 3: GET POST DELETE
            dependiendo del metodo la estructura varía un poco (get va sin body y resourceParameters cambian de sitio)
            Los resourceParameters pueden ir en el cuerpo (en post) o en la resourceChain (post o get, separados por él?)

            el objetivo, o request target, es el path, puede tener distintas formas

            por ejemplo METODO /dir/index.php?param1=value1&city=Ourense VERSION
            resourceChain = /dir/index.php?param1=value1
            resourceName = dir/index.php
            resourcePath = {dir, index.php}
            resourceParameters = param1=value1 y city=Ourense
         */

        contentLength = 0;
        content = null;
        resourceParameters = new LinkedHashMap<>();
        headerParameters = new LinkedHashMap<>();

        //Nunca salta null porque nunca hay EOF a menos que se cierre
        //Si se bloquea es porque esta esperando a recibir datos, y la request deberia llegar junta
        try {
            BufferedReader br = new BufferedReader(reader);
            //Leer Request Line
            //Parsear la linea de request
            String requestLine;
            if (!br.ready() || (requestLine = br.readLine()) == null || requestLine.isEmpty()) {
                throw new HTTPParseException("No request line");
            }
            this.procesarRequestLine(requestLine);

            //Leer header lines
            //Parsear las request headers (si no esta vacío es request, si esta vacío es separador de body), si es null es fin de stream, si no ready se bloquea
            String headerLine = null;
            while (br.ready() && (headerLine = br.readLine()) != null && !headerLine.isEmpty()) { //Repite hasta llegar a la línea vacía antes del body o encontrar fin de reader (malformado)
                this.procesarHeaderLine(headerLine);
            }
            if (headerLine == null || !headerLine.isEmpty()) throw new HTTPParseException();

            //Parsear cuerpo si existe
            if (contentLength != 0) {

                StringBuilder sb = new StringBuilder();
                char[] read = new char[4096];
                int leido = 0;
                int longitud = contentLength;
                while (longitud > 0 && br.ready() && (leido = br.read(read)) != -1) {
                    sb.append(new String(read, 0, leido));
                    longitud -= leido;
                }
                if (longitud != 0) throw new HTTPParseException();

                this.content = sb.toString();

                if (content.length() != contentLength) throw new HTTPParseException();

                if (method == HTTPRequestMethod.POST) {
                    if (headerParameters.containsKey(HTTPHeaders.CONTENT_TYPE.getHeader())
                            && headerParameters.get(HTTPHeaders.CONTENT_TYPE.getHeader()).startsWith(MIME.FORM.getMime())) {
                        //Parsear caracteres no alfanuméricos
                        //Si aparece un %, es un carácter escapado
                        //los espacios se convierten a +
                        content = URLDecoder.decode(content, StandardCharsets.UTF_8);
                    }
                    procesarResourceParameters(content);
                }
            }
        } catch (Exception e) { //Content length existe, pero no es un numero
            if (e instanceof IOException || e instanceof HTTPParseException) throw e;
            else throw new HTTPParseException(e);
        }
    }

    /**
     * Processes and parses te HTTPRequest header so it can be split onto its different branches
     *
     * @param headerLine The header of the HTTP request
     * @throws HTTPParseException In case something goes wrong during the HTTP parsing (yes, it goes boom)
     */
    private void procesarHeaderLine(String headerLine) throws HTTPParseException {
        String[] headerParts = headerLine.split(": ");
        //mal formateado
        if (headerParts.length != 2) throw new HTTPParseException();
        if (headerParts[0].equals(HTTPHeaders.CONTENT_LENGTH.getHeader())) {
            this.contentLength = Integer.parseInt(headerParts[1]);
            if (contentLength < 0) throw new HTTPParseException(); //valor negativo
        }
        //Si está repetido el header está mal formado
        if (headerParameters.put(headerParts[0], headerParts[1]) != null) throw new HTTPParseException();
    }

    /**
     * Processes and parses te HTTPRequest requestLine so it can be split onto its different branches
     *
     * @param requestLine The part where the request lies in also with the Method
     * @throws HTTPParseException In case something goes wrong during the HTTP parsing (yes, it goes boom)
     */
    private void procesarRequestLine(String requestLine) throws HTTPParseException {
        String[] requestParts = requestLine.split(" ");
        if (requestParts.length != 3) throw new HTTPParseException("Invalid request line");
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
                throw new HTTPParseException("Unknown method");
        }

        //Parsear la resourceChain

        //sin url
        if (requestParts[1].isEmpty()) throw new HTTPParseException("Missing request objective");
        this.resourceChain = requestParts[1];

        String[] resourceSplit = resourceChain.substring(1).split("\\?");
        // hay demasiados ?, solo puede haber 1 para separar los resourceHeaders
        if (resourceSplit.length > 2) throw new HTTPParseException();
        this.resourceName = resourceSplit[0];
        if (resourceSplit.length == 2) {
            //Hay resourceParameters
            //Se esperan pero estan vacios
            if (resourceSplit[1].isEmpty()) throw new HTTPParseException();
            this.procesarResourceParameters(resourceSplit[1]);
        }
        // "".split(Char) devuelve [""] se pide que devuelva []
        // ES UN EDGE-CASE DE JAVA (Normalmente se carga las posiciones más a la derecha vacías),
        if (resourceName.isEmpty()) resourcePath = " ".split(" ");
        else resourcePath = resourceName.split("/");


        //Parsear la version
        if (!requestParts[2].equals(HTTPHeaders.HTTP_1_1.getHeader())) {
            throw new HTTPParseException("Version not accepted");
        }//se asume que son 1.1 siempre
        this.HttpVersion = requestParts[2];
    }

    /**
     * Processes and parses the parameters so it can be split onto an array of parameters
     *
     * @param line A line with all the parameters
     * @throws HTTPParseException In case something goes wrong during the HTTP parsing (yes, it goes boom)
     */
    private void procesarResourceParameters(String line) throws HTTPParseException {
        String[] params = line.split("&");
        // la request es el ? seguida de & sin campos en este if
        if (params.length == 0) throw new HTTPParseException();

        for (String param : params) {
            String[] paramSplit = param.split("=");
            //El parametro campo=valor esta mal formateado
            if (paramSplit.length != 2) throw new HTTPParseException();
            resourceParameters.put(paramSplit[0], paramSplit[1]);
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
     * Auxiliary.
     *
     * @return the length of the resourcePath
     */
    public int getResourcePathSize() {
        return this.resourcePath.length;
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
