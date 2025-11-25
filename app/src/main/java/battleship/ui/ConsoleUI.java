package battleship.ui;

import battleship.BattleshipP2P;

public class ConsoleUI implements IUI {
    @Override
    public void start() {
        // Reusa tu implementacion por consola P2P
        new BattleshipP2P().iniciar();
    }
}
