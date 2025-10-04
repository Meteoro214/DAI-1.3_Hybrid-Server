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

import java.io.IOException;
import java.io.StringWriter;
import java.io.Writer;
import java.util.*;

/**
 * Implemented.
 * Class that represents an HTTP Response.
 */
public class HTTPResponse {

    private HTTPResponseStatus status;
    private String version;
    private String content;
    private final Map<String, String> parameters;


    /**
     * Implemented.
     * Creates and initialises an HTTPResponse
     */
    public HTTPResponse() {
        this.status = null;
        this.version = null;
        this.content = null;
        this.parameters = new LinkedHashMap<>();
    }

    /**
     * Implemented.
     * Getter that provides you with the Response Status given by the server
     *
     * @return the HTTP Response Status (usually 200 OK)
     */
    public HTTPResponseStatus getStatus() {
        return status;
    }

    /**
     * Implemented.
     * Setter that sets the Response Status to the specified status
     *
     * @param status The Response Status of the Request
     */
    public void setStatus(HTTPResponseStatus status) {
        this.status = status;
    }

    /**
     * Implemented.
     * Getter that gives you the HTTP's Version  god knows
     *
     * @return HTTP version
     */
    public String getVersion() {
        return this.version;
    }

    /**
     * Implemented.
     * Setter that sets or HTTP's version
     *
     * @param version the version currently on use
     */
    public void setVersion(String version) {
        this.version = version;
    }

    /**
     * Implemented.
     * Getter that provides you with the HTTP's response contents
     *
     * @return the content or the response
     */
    public String getContent() {
        return this.content;
    }

    /**
     * Implemented.
     * Setter that sets the contents or the HTTP response
     * This getter also add automatically the content's size header so you don't have to add it manually
     *
     * @param content the contents you want to send as an HTTP Response
     */
    public void setContent(String content) {
        this.content = content;
        // Añade el header de tamaño de contenido, NO se espera que se introduzca manualmente
        this.putParameter(HTTPHeaders.CONTENT_LENGTH.getHeader(), Integer.toString(content.getBytes().length));
    }

    /**
     * Implemented.
     * Getter that gives you all the HTTP response parameters
     *
     * @return A Map with all the URL's parameters
     */
    public Map<String, String> getParameters() {
        return this.parameters;
    }

    /**
     * Implemented.
     * Adds a new parameter to the current map of parameters
     *
     * @param name  name of the parameter (Key)
     * @param value Value of the corresponding parameter (Value)
     * @return previous value, or null
     */
    public String putParameter(String name, String value) {
        return this.parameters.put(name, value);
    }

    /**
     * Implemented.
     * Checks whenever a chain has a certain parameter checking on the Map of parameters
     *
     * @param name Name (Key) of the parameter you want to look for
     * @return Returns whether the parameter exists in the Map or not
     */
    public boolean containsParameter(String name) {
        return this.parameters.containsKey(name);
    }

    /**
     * Implemented.
     * Removes a parameter from the Map of parameters
     *
     * @param name Name (Key) of the parameter to look for to delete
     * @return Returns the name of the deleted parameter or null if said parameter never existed
     */
    public String removeParameter(String name) {
        return this.parameters.remove(name);
    }

    /**
     * Implemented.
     * Removes all the parameters from the Map of parameters
     *
     */
    public void clearParameters() {
        this.parameters.clear();
    }

    /**
     * Implemented.
     * Lists all the parameters that are in the Map of parameters
     *
     * @return A list with all the parameters and their corresponding values
     */
    public List<String> listParameters() {
        List<String> toRet = new ArrayList<>(this.parameters.size());
        toRet.addAll(this.parameters.keySet());
        return toRet;
    }

    /**
     * Implemented,
     * Creates a StringBuilder with the corresponding HTTPResponse and sends it to the writer
     *
     * @param writer the writer where the Response is sent.
     * @throws IOException This is thrown in case something goes wrong with the writer.write() instruction
     */
    public void print(Writer writer) throws IOException {
        //Crea un sb con la HTTPResponse y luego lo escribe en el writer
        //La estructura de un HTTPResponse es:
      /*
        Version Código Status \r\n
        Header: ValorDeHeader \r\n (tantos como toquen)
        (Si existe contenido)
        \r\n Contenido


       Version es HTTP/1.1, Código 200 por ejemplo, Status se corresponde al código, por ejemplo OK
       Puede haber muchos headers
       La línea en blanco antes del contenido CREO que es obligatoria aun sin contenido, google no ayuda
       */

        final StringBuilder sb = new StringBuilder();
        sb.append(this.getVersion()).append(" ");
        sb.append(this.getStatus().getCode()).append(" ").append(this.getStatus().getStatus()).append("\r\n");
        for (Map.Entry<String, String> entry : this.getParameters().entrySet()) {
            sb.append(entry.getKey()).append(": ").append(entry.getValue()).append("\r\n");
        }
        //La línea en blanco antes del contenido CREO que es obligatoria aun sin contenido, google no ayuda
        sb.append("\r\n");
        if (this.getContent() != null) {
            sb.append(this.getContent());
        }
        //la excepción salta del writer.write si falla algo
        writer.write(sb.toString());
    }

    /**
     * Pre-Implemented.
     * Formats the HTTPResponse as a readable String
     *
     * @return this HTTPResponse, as a String
     * @throws RuntimeException if something goes wrong
     */
    @Override
    public String toString() {
        try (final StringWriter writer = new StringWriter()) {
            this.print(writer);

            return writer.toString();
        } catch (IOException e) {
            throw new RuntimeException("Unexpected I/O exception", e);
        }
    }
}
