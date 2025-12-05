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

import java.util.ArrayList;
import java.util.List;

/**
 * TODO Document
 */
public class Configuration {
    private int httpPort;
    private int numClients;
    private String webServiceURL;

    private String dbUser;
    private String dbPassword;
    private String dbURL;

    private List<ServerConfiguration> servers;

    /**
     * TODO Document
     */
    public Configuration() {
        this(8888, 50, null, "hsdb", "hsdbpass", "jdbc:mysql://localhost:3306/hstestdb", new ArrayList<>());
    }

    /**
     * TODO Document
     *
     * @param httpPort
     * @param numClients
     * @param webServiceURL
     * @param dbUser
     * @param dbPassword
     * @param dbURL
     * @param servers
     */
    public Configuration(
            int httpPort, int numClients, String webServiceURL, String dbUser, String dbPassword, String dbURL,
            List<ServerConfiguration> servers
    ) {
        this.httpPort = httpPort;
        this.numClients = numClients;
        this.webServiceURL = webServiceURL;
        this.dbUser = dbUser;
        this.dbPassword = dbPassword;
        this.dbURL = dbURL;
        this.servers = servers;
    }

    /**
     * TODO Document
     * @return
     */
    public int getHttpPort() {
        return httpPort;
    }

    /**
     * TODO Document
     * @param httpPort
     */
    public void setHttpPort(int httpPort) {
        this.httpPort = httpPort;
    }

    /**
     * TODO Document
     * @return
     */
    public int getNumClients() {
        return numClients;
    }

    /**
     * TODO Document
     * @param numClients
     */
    public void setNumClients(int numClients) {
        this.numClients = numClients;
    }

    /**
     * TODO Document
     * @return
     */
    public String getWebServiceURL() {
        return webServiceURL;
    }

    /**
     * TODO Document
     * @param webServiceURL
     */
    public void setWebServiceURL(String webServiceURL) {
        this.webServiceURL = webServiceURL;
    }

    /**
     * TODO Document
     * @return
     */
    public String getDbUser() {
        return dbUser;
    }

    /**
     * TODO Document
     * @param dbUser
     */
    public void setDbUser(String dbUser) {
        this.dbUser = dbUser;
    }

    /**
     * TODO Document
     * @return
     */
    public String getDbPassword() {
        return dbPassword;
    }

    /**
     * TODO Document
     * @param dbPassword
     */
    public void setDbPassword(String dbPassword) {
        this.dbPassword = dbPassword;
    }

    /**
     * TODD Document
     * @return
     */
    public String getDbURL() {
        return dbURL;
    }

    /**
     * TODO Document
     * @param dbURL
     */
    public void setDbURL(String dbURL) {
        this.dbURL = dbURL;
    }

    /**
     * TODO Document
     * @return
     */
    public List<ServerConfiguration> getServers() {
        return servers;
    }

    /**
     * TODO Document
     * @param servers
     */
    public void setServers(List<ServerConfiguration> servers) {
        this.servers = servers;
    }
}
