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

/**
 * TODO Document
 */
public class ServerConfiguration {
    private String name;
    private String wsdl;
    private String namespace;
    private String service;
    private String httpAddress;

    /**
     * TODO Document
     */
    public ServerConfiguration() {
    }

    /**
     * TODO Document
     */
    public ServerConfiguration(String name, String wsdl, String namespace, String service, String httpAddress) {
        this.name = name;
        this.wsdl = wsdl;
        this.namespace = namespace;
        this.service = service;
        this.httpAddress = httpAddress;
    }

    /**
     * TODO Document
     */
    public String getName() {
        return name;
    }

    /**
     * TODO Document
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * TODO Document
     */
    public String getWsdl() {
        return wsdl;
    }

    /**
     * TODO Document
     */
    public void setWsdl(String wsdl) {
        this.wsdl = wsdl;
    }

    /**
     * TODO Document
     */
    public String getNamespace() {
        return namespace;
    }

    /**
     * TODO Document
     */
    public void setNamespace(String namespace) {
        this.namespace = namespace;
    }

    /**
     * TODO Document
     */
    public String getService() {
        return service;
    }

    /**
     * TODO Document
     */
    public void setService(String service) {
        this.service = service;
    }

    /**
     * TODO Document
     */
    public String getHttpAddress() {
        return httpAddress;
    }

    /**
     * TODO Document
     */
    public void setHttpAddress(String httpAddress) {
        this.httpAddress = httpAddress;
    }
}
