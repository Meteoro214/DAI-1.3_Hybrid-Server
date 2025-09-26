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
import java.util.List;
import java.util.Map;

public class HTTPResponse {

  private HTTPResponseStatus status;


  /**
   *
   *
   */
  public HTTPResponse() {
  }

  /**
   * Getter that provides you with the Response Status given by the server
   *
   * @return the HTTP Response Status (usually 200 OK)
   */
  public HTTPResponseStatus getStatus() {
    return status;
  }


  /**
   * Setter that sets the Response Status to the specified status
   *
   * @param status The Response Status of the Request
   */
  public void setStatus(HTTPResponseStatus status) {
    this.status = status;
  }

  /**
   * Getter that gives you the [the what you may ask, idk atm] Version
   *
   * @return
   */
  public String getVersion() {
    return null;
  }

  /**
   * TODO Completar
   *
   * @param version
   */
  public void setVersion(String version) {
  }


  /**
   * TODO Completar
   *
   * @return
   */
  public String getContent() {
    return null;
  }


  /**
   * TODO Completar
   *
   * @param content
   */
  public void setContent(String content) {
  }


  /**
   * TODO Completar
   *
   * @return
   */
  public Map<String, String> getParameters() {
    return null;
  }


  /**
   * TODO Completar
   *
   * @param name
   * @param value
   * @return
   */
  public String putParameter(String name, String value) {
    return null;
  }


  /**
   * TODO Completar
   *
   * @param name
   * @return
   */
  public boolean containsParameter(String name) {
    return false;
  }


  /**
   * TODO Completar
   *
   * @param name
   * @return
   */
  public String removeParameter(String name) {
    return null;
  }


  /**
   * TODO Completar
   */
  public void clearParameters() {
  }


  /**
   * TODO Completar
   *
   * @return
   */
  public List<String> listParameters() {
    return null;
  }


  /**
   * TODO Completar
   * @param writer
   * @throws IOException
   */
  public void print(Writer writer) throws IOException {
  }

  /**
   * Pre-Implemented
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
