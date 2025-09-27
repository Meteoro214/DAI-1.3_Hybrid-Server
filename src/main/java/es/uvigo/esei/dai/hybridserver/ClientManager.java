package es.uvigo.esei.dai.hybridserver;

import java.io.*;
import java.net.Socket;

public class ClientManager implements Runnable {

    Socket clientSocket;

    ClientManager(Socket soc) {
        clientSocket = soc;
    }


    @Override
    public void run() {

        OutputStream outputStream;
        DataInputStream dataInputStream;
        try (InputStream inputStream = clientSocket.getInputStream()) {
            outputStream = clientSocket.getOutputStream();
            dataInputStream = new DataInputStream(new BufferedInputStream(inputStream));

            DataOutputStream dataOutputStream = new DataOutputStream(new BufferedOutputStream(outputStream));
            boolean parar = false;
            while (!parar) {
                String filename = dataInputStream.readUTF();
                if (filename.equals("quit")) parar = !parar;
                else {
                    File file = new File(filename);

                    if (file.exists()) {
                        dataOutputStream.writeUTF("found");
                        dataOutputStream.flush();
                        try (BufferedInputStream bufferedFileInputStream = new BufferedInputStream(new FileInputStream(file))) {
                            long tam = file.length();
                            dataOutputStream.writeLong(tam);
                            int leidos = 0;
                            byte almacen[] = new byte[4096];
                            while ((leidos = bufferedFileInputStream.read(almacen)) != -1) {
                                dataOutputStream.write(almacen, 0, leidos);
                            }
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    } else {
                        dataOutputStream.writeUTF("quit");
                        dataOutputStream.flush();
                    }
                }
            }


        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}

