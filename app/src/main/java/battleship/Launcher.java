package battleship;

import battleship.ui.ConsoleUI;
import battleship.ui.IUI;
import battleship.ui.SwingUI;

import javax.swing.*;

public class Launcher {
    public static void main(String[] args) {
        String[] opciones = {"Consola (P2P)", "Gráfica (demo local)"};
        int sel = JOptionPane.showOptionDialog(
                null,
                "Elige tipo de interfaz:",
                "Battleship – Extensibilidad",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.QUESTION_MESSAGE,
                null,
                opciones,
                opciones[0]
        );

        IUI ui = (sel == 1) ? new SwingUI() : new ConsoleUI();
        ui.start();
    }
}
