package battleship;

public class BattleshipApp {

    public static void main(String[] args) {
        JuegoBattleship juego = new JuegoBattleship();
        Comunicador comunicador = new SocketComunicador();
        InterfazUsuario ui = new ConsolaInterfazUsuario();

        PartidaP2P partida = new PartidaP2P(juego, comunicador, ui);
        partida.iniciar();
    }
}
