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

/**
 * Pre-Implemented.
 * Enum class to hold MIME types.
 */
public enum MIME {
    APPLICATION_XML("application/xml"),
    FORM("application/x-www-form-urlencoded"),
    TEXT_HTML("text/html");

    private String mime;

    private MIME(String mime) {
        this.mime = mime;
    }

    public String getMime() {
        return this.mime;
    }
}