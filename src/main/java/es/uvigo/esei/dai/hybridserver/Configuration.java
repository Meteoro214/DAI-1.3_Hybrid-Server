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
 * This class hold all the Configuration elements for the HybridServer
 * This allows an easier server configuration
 * TODO reformat and make this documentation better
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
     * Constructor function that creates a configuration instance with the default configuration
     */
    public Configuration() {
        this(8888, 50, null, "hsdb", "hsdbpass", "jdbc:mysql://localhost:3306/hstestdb", new ArrayList<>());
    }

    /**
     * Constructor function that creates a configuration instance based on custom parameters.
     *
     * @param httpPort      The server's port
     * @param numClients    The server's max number of clients
     * @param webServiceURL The server's service URL
     * @param dbUser        The server's database username
     * @param dbPassword    The server's database password
     * @param dbURL         The server's database URL
     * @param servers       The server's servers list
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
     * Getter that gives you the server's HTTP port
     *
     * @return httpPort The server's current HTTP Port
     */
    public int getHttpPort() {
        return httpPort;
    }

    /**
     * Getter that updates the server's HTTP port
     *
     * @param httpPort The new HTTP port
     */
    public void setHttpPort(int httpPort) {
        this.httpPort = httpPort;
    }

    /**
     * Setter that gives you the max number of clients that can connect simultaneously
     *
     * @return numClients The max number of clients that can be connected
     */
    public int getNumClients() {
        return numClients;
    }

    /**
     * Getter that updates the max number of clients connected on the server at a certain time
     *
     * @param numClients The new max number of clients
     */
    public void setNumClients(int numClients) {
        this.numClients = numClients;
    }

    /**
     * Getter that gives you the Web Service URL
     *
     * @return webServiceURL the web service URL from the server's configuration
     */
    public String getWebServiceURL() {
        return webServiceURL;
    }

    /**
     * Setter that updates the configuration's web service's URL
     *
     * @param webServiceURL the new web services URL
     */
    public void setWebServiceURL(String webServiceURL) {
        this.webServiceURL = webServiceURL;
    }

    /**
     * Getter that gives you the configuration's database user
     *
     * @return bdUser The configuration's database user
     */
    public String getDbUser() {
        return dbUser;
    }

    /**
     * Setter that updates the configuration's database user
     *
     * @param dbUser The new configuration's database user (username)
     */
    public void setDbUser(String dbUser) {
        this.dbUser = dbUser;
    }

    /**
     * Getter that gives you the configuration's database password
     *
     * @return dbPassword The configuration's database password
     */
    public String getDbPassword() {
        return dbPassword;
    }

    /**
     * Setter that updates the configuration's database password
     *
     * @param dbPassword The new configuration's database password
     */
    public void setDbPassword(String dbPassword) {
        this.dbPassword = dbPassword;
    }

    /**
     * Getter that gives you the configuration's database access URL (mySQL)
     *
     * @return dbURL The configuration's database access URL
     */
    public String getDbURL() {
        return dbURL;
    }

    /**
     * Setter that updates the configuration's database access URL
     *
     * @param dbURL The new configuration's database access URL
     */
    public void setDbURL(String dbURL) {
        this.dbURL = dbURL;
    }

    /**
     * Getter that provides you with a list of all the configuration's servers
     *
     * @return servers A list that holds all the configuration's servers
     */
    public List<ServerConfiguration> getServers() {
        return servers;
    }

    /**
     * Setter that updates the configuration's server list
     *
     * @param servers The new configuration's server list
     */
    public void setServers(List<ServerConfiguration> servers) {
        this.servers = servers;
    }
}
