package battleship;

import java.io.*;
import java.net.*;

public class SocketComunicador implements Comunicador {

    private ServerSocket serverSocket;
    private Socket socket;
    private PrintWriter salida;
    private BufferedReader entrada;

    public SocketComunicador() {
    }

    @Override
    public void iniciarComoServidor(int puerto) throws IOException {
        serverSocket = new ServerSocket(puerto);
        socket = serverSocket.accept();
        configurarFlujos();
    }

    @Override
    public void conectarA(String host, int puerto) throws IOException {
        socket = new Socket(host, puerto);
        configurarFlujos();
    }

    private void configurarFlujos() throws IOException {
        salida = new PrintWriter(socket.getOutputStream(), true);
        entrada = new BufferedReader(new InputStreamReader(socket.getInputStream()));
    }

    @Override
    public void enviar(String mensaje) throws IOException {
        if (salida == null) {
            throw new IOException("Salida no inicializada");
        }
        salida.println(mensaje);
    }

    @Override
    public String recibir() throws IOException {
        if (entrada == null) {
            throw new IOException("Entrada no inicializada");
        }
        return entrada.readLine();
    }

    @Override
    public void cerrar() throws IOException {
        if (entrada != null) entrada.close();
        if (salida != null) salida.close();
        if (socket != null) socket.close();
        if (serverSocket != null) serverSocket.close();
    }
}
