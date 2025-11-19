package battleship;

import java.io.IOException;

public interface Comunicador {

    void iniciarComoServidor(int puerto) throws IOException;

    void conectarA(String host, int puerto) throws IOException;

    void enviar(String mensaje) throws IOException;

    String recibir() throws IOException;

    void cerrar() throws IOException;
}
