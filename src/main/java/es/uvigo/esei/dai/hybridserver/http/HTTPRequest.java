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
import java.io.Reader;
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
     * @param reader
     * @throws IOException
     * @throws HTTPParseException
     */
    public HTTPRequest(Reader reader) throws IOException, HTTPParseException {
        // TODO Completar. Cualquier error en el procesado debe lanzar una HTTPParseException
    }

    /**
     * Implemented.
     *
     * @return
     */
    public HTTPRequestMethod getMethod() {
        return this.method;
    }

    /**
     * Implemented.
     *
     * @return
     */
    public String getResourceChain() {
        return this.resourceChain;
    }

    /**
     * Implemented.
     *
     * @return
     */
    public String[] getResourcePath() {
        return this.resourcePath;
    }

    /**
     * Implemented.
     *
     * @return
     */
    public String getResourceName() {
        return this.resourceName;
    }

    /**
     * Implemented.
     *
     * @return
     */
    public Map<String, String> getResourceParameters() {
        return this.resourceParameters;
    }

    /**
     * Implemented.
     *
     * @return
     */
    public String getHttpVersion() {
        return this.HttpVersion;
    }

    /**
     * Implemented.
     *
     * @return
     */
    public Map<String, String> getHeaderParameters() {
        return this.headerParameters;
    }

    /**
     * Implemented.
     *
     * @return
     */
    public String getContent() {
        return this.content;
    }

    /**
     * Implemented.
     *
     * @return
     */
    public int getContentLength() {
        return this.contentLength;
    }

    /**
     * Pre-Implemented.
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
