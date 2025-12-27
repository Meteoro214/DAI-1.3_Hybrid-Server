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

import java.io.Reader;

/**
 * TODO Implement
 * This class takes care of converting the Configuration XML into a Configuration instance so we can load the server with said config
 */
public class XMLConfigurationLoader {

    /**
     *  This function creates an instance of Configuration with the info provided by the reader (XML file)
     * @param reader The reader that has the XML info
     * @return Returns a Configuration instance with all the info provided by the input reader
     * @throws Exception before something goes ka-put we go ka-boom
     */
    public Configuration load(Reader reader) throws Exception {
        // TODO Cargar la configuración desde el XML a través del flujo de entrada (reader).
        return null;
    }
}
