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
import java.text.ParseException;
import java.util.HashMap;
import java.util.Map;

public class HTTPRequest {

    private HTTPRequestMethod method;
    private String resourceChain;
    private String[] resourcePath;
    private String resourceName;
    private Map<String, String> resourceParameters;
    private String HttpVersion;
    private Map<String, String> headerParameters;
    private String content;
    private int contentLength;

    /**
     * TODO Completar. Cualquier error en el procesado debe lanzar una HTTPParseException
     * 
     * Creates and initializes a new HTTPRequest object
     * 
     * @param reader
     * @throws IOException This Exception is thrown if something goes wrong and is not related to the HTTPRequest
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

        contentLength = 0;
        content = null;
        resourceParameters = new HashMap<String, String>();
        headerParameters = new HashMap<String, String>();
        try(BufferedReader br = new BufferedReader(reader)) {
            //Parsear la linea de request
            String requestLine = br.readLine();
            if(requestLine == null) throw new HTTPParseException();
            String[] requestParts = requestLine.split(" ");
            if(requestParts.length != 3) throw new HTTPParseException();
            //Parsear el metodo
            switch (requestParts[0]) {
                case "HEAD" :
                    this.method = HTTPRequestMethod.HEAD;
                    break;
                case "GET" :
                    this.method = HTTPRequestMethod.GET;
                    break;
                case "POST" :
                    this.method = HTTPRequestMethod.POST;
                    break;
                case "PUT" :
                    this.method = HTTPRequestMethod.PUT;
                    break;
                case "DELETE" :
                    this.method = HTTPRequestMethod.DELETE;
                    break;
                case "TRACE" :
                    this.method = HTTPRequestMethod.TRACE;
                    break;
                case "OPTIONS" :
                    this.method = HTTPRequestMethod.OPTIONS;
                    break;
                case "CONNECT" :
                    this.method = HTTPRequestMethod.CONNECT;
                    break;
                default :
                    throw new HTTPParseException();
            }
        //Parsear la resourceChain







        //Parsear la version
//        if(!requestParts[2].equals(HTTPHeaders.HTTP_1_1.getHeader())) throw new HTTPParseException();
  //se permiten versiones mas modernas??
        this.HttpVersion = requestParts[2];

        //Parsear las request headers (si no esta vacio es request, si esta vacio es separador)
        String headerLine = br.readLine();
        while(!headerLine.isEmpty()) { //Repite hasta llegar al body
            String[] headerParts = headerLine.split(": ");
            if(headerParts.length != 2) throw new HTTPParseException();
            if (headerParts[0].equals(HTTPHeaders.CONTENT_LENGTH.getHeader())){
                this.contentLength = Integer.parseInt(headerParts[1]);
            }else{
                headerParameters.put(headerParts[0], headerParts[1]);
            }
        }

        //Parsear cuerpo si existe
        if(contentLength != 0 ){
            StringBuilder sb = new StringBuilder();
            String read;
            while ((read = br.readLine()) != null) {
                sb.append(read);
            }
            this.content = sb.toString();
            if(content.length() != contentLength) throw new HTTPParseException();
        }
        } catch (NumberFormatException e) {
            throw new HTTPParseException();
        }
    }

    /**
     * Implemented.
     * Getter that gets the Method of the HTTPRequest (GET, POST or DELETE)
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
     * Will give a null value if there are no parameters
     *
     * @return Request's Map of parameters or null if there are no parameters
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
     * Will give a null value if there are no parameter headers
     * 
     * @return Request's Map of Parameter Headers or null if there are no parameter headers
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
     * Getter that gives you the Request's content lenght
     * Will give a null value if the request came with no content, meaning there is no content lenght
     *
     * @return Request's content lenght as a int or a null value if there's no content (no content = no content lenght)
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
