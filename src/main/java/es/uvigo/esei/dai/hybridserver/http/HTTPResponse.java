/**
 *  HybridServer
 *  Copyright (C) 2025 Miguel Reboiro-Jato
 *  
 *  This program is free software: you can redistribute it and/or modify
 *  it under the terms of the GNU General Public License as published by
 *  the Free Software Foundation, either version 3 of the License, or
 *  (at your option) any later version.
 *  
 *  This program is distributed in the hope that it will be useful,
 *  but WITHOUT ANY WARRANTY; without even the implied warranty of
 *  MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *  GNU General Public License for more details.
 *  
 *  You should have received a copy of the GNU General Public License
 *  along with this program.  If not, see <http://www.gnu.org/licenses/>.
 */
package es.uvigo.esei.dai.hybridserver.http;

import java.io.IOException;
import java.io.StringWriter;
import java.io.Writer;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class HTTPResponse {

  private HTTPResponseStatus status;
  private String version;
  private String content;
  private final Map<String, String> parameters;


  /**
   * Implemented.
   *
   */
  public HTTPResponse() {
    this.status = null;
    this.version = null;
    this.content = null;
    this.parameters = new HashMap<>();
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
   * Getter that gives you the [the what you may ask, idk atm] Version
   *
   * @return
   */
  public String getVersion() {
    return this.version;
  }

  /**
   * Implemented.
   *
   * @param version
   */
  public void setVersion(String version) {
     this.version = version;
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
   * @param content
   */
  public void setContent(String content) {
    this.content = content;
  }

  /**
   * Implemented.
   *
   * @return
   */
  public Map<String, String> getParameters() {
    return this.parameters;
  }

  /**
   * Implemented.
   *
   * @param name
   * @param value
   * @return
   */
  public String putParameter(String name, String value) {
    return this.parameters.put(name,value);
  }

  /**
   * Implemented.
   *
   * @param name
   * @return
   */
  public boolean containsParameter(String name) {
    return this.parameters.containsKey(name);
  }

  /**
   * Implemented.
   *
   * @param name
   * @return
   */
  public String removeParameter(String name) {
    return this.parameters.remove(name);
  }

  /**
   * Implemented.
   *
   */
  public void clearParameters() {
    this.parameters.clear();
  }

  /**
   * Implemented.
   *
   * @return
   */
  public List<String> listParameters() {
    List<String> toRet = new ArrayList<>(this.parameters.size());
      toRet.addAll(this.parameters.keySet());
    return toRet;
  }

  /**
   * TODO Completar
   *
   * @param writer
   * @throws IOException
   */
  public void print(Writer writer) throws IOException {
    //Meterle al writer la HTTPResponse, buscar el formato y tal
    //la excepcion ni idea cuando salta

    //Copiarle la estrucutra del toString de request


  }

  /**
   * Pre-Implemented.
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
