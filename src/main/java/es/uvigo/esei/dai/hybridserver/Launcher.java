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

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;

public class Launcher {

    /**
     * TODO Ejecutar el servidor
     *
     * @param args
     */
    public static void main(String[] args) {
        System.out.println("Iniciando aplicacion, escribir quit para detener el servidor");
        try (HybridServer hybridServer = new HybridServer()) {
            hybridServer.start();
            BufferedReader teclado = new BufferedReader(new InputStreamReader(System.in));
            while (!teclado.readLine().equalsIgnoreCase("quit")) ;
        } catch (IOException e) {
            System.err.println("Se ha producido un error de IO:");
            e.printStackTrace();
        }
        System.out.println("Finalizando aplicacion");
    }
}
