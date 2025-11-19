package battleship;

public interface InterfazUsuario {

    String pedirNombreJugador();

    int pedirModoConexion();   // 1 = servidor, 2 = cliente

    String pedirDireccionServidor();

    int[] pedirCoordenadasDisparo();

    void mostrarTableroPropio(JuegoBattleship juego);

    void mostrarTableroEnemigo(JuegoBattleship juego);

    void mostrarMensaje(String mensaje);
}
