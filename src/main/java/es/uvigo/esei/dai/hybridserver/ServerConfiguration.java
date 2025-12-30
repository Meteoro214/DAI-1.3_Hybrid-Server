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
 * This class takes care of the Server's configuration that will be stored in an instance of this class once it gets
 * converted from the xml configuration files
 */
public class ServerConfiguration {
    private String name;
    private String wsdl;
    private String namespace;
    private String service;
    private String httpAddress;

    /**
     * Constructor function that creates an empty ServerConfiguration
     */
    public ServerConfiguration() {
    }

    /**
     * Constructor function that creates a new ServerConfiguration object, that is loaded during server startup
     *
     * @param name        The server's name
     * @param wsdl        The server's wsdl
     * @param namespace   The server's namespace
     * @param service     The server's service that they provide
     * @param httpAddress The server's address (http)
     */
    public ServerConfiguration(String name, String wsdl, String namespace, String service, String httpAddress) {
        this.name = name;
        this.wsdl = wsdl;
        this.namespace = namespace;
        this.service = service;
        this.httpAddress = httpAddress;
    }

    /**
     * Getter that gives you the name of the server
     *
     * @return name The server's name
     */
    public String getName() {
        return name;
    }

    /**
     * Setter that updates the name of a server
     *
     * @param name New name for the server
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * Getter that gives you the server's wsdl
     *
     * @return wsdl The server's wsdl
     */
    public String getWsdl() {
        return wsdl;
    }

    /**
     * Setter that updates the wsdl of a server
     *
     * @param wsdl The server's wsdl
     */
    public void setWsdl(String wsdl) {
        this.wsdl = wsdl;
    }

    /**
     * Getter that gives you the server's namespace
     *
     * @return namespace The server's namespace
     */
    public String getNamespace() {
        return namespace;
    }

    /**
     * Setter that updates the server's namespace
     *
     * @param namespace The new namespace for the server
     */
    public void setNamespace(String namespace) {
        this.namespace = namespace;
    }

    /**
     * Getter that gives you the server's service
     *
     * @return service The server's service
     */
    public String getService() {
        return service;
    }

    /**
     * Setter that updates the server's service
     *
     * @param service The new server's service
     */
    public void setService(String service) {
        this.service = service;
    }

    /**
     * Getter that gives you the server's HTTP address (a.k.a. the URL)
     *
     * @return httpAddress The server's HTTP Address
     */
    public String getHttpAddress() {
        return httpAddress;
    }

    /**
     * Setter that updates the server's HTTPAddress
     *
     * @param httpAddress The new server's HTTPAddress
     */
    public void setHttpAddress(String httpAddress) {
        this.httpAddress = httpAddress;
    }
}
