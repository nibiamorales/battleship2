package battleship.ui;

import battleship.JuegoBattleship;

import javax.swing.*;
import java.awt.*;
import java.util.Random;

public class SwingUI implements IUI {
    private static final int N = 10;
    private final JButton[][] enemyButtons = new JButton[N][N];
    private final JTextArea info = new JTextArea(8, 40);
    private final JuegoBattleship juego = new JuegoBattleship(); 
    private final Random rnd = new Random();

    @Override
    public void start() {
        // coloca barcos propios automaticamente 
        juego.colocarBarcosAutomaticamente();

        SwingUtilities.invokeLater(() -> {
            JFrame f = new JFrame("Battleship - GUI (demo local)");
            f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            JPanel root = new JPanel(new BorderLayout(8,8));

            JPanel grid = new JPanel(new GridLayout(N, N, 2, 2));
            for (int r = 0; r < N; r++) {
                for (int c = 0; c < N; c++) {
                    JButton b = new JButton("?");
                    b.setMargin(new Insets(1,1,1,1));
                    final int fr = r, fc = c;
                    b.addActionListener(ev -> onShot(fr, fc, b));
                    enemyButtons[r][c] = b;
                    grid.add(b);
                }
            }

            info.setEditable(false);
            info.setText("Demo GUI local:\n"
                    + "- Tu tablero se colocó automáticamente.\n"
                    + "- Da clic en el tablero enemigo para disparar.\n"
                    + "- El enemigo responde simulado (50% impacto).\n");

            root.add(grid, BorderLayout.CENTER);
            root.add(new JScrollPane(info), BorderLayout.SOUTH);
            f.setContentPane(root);
            f.pack();
            f.setLocationRelativeTo(null);
            f.setVisible(true);
        });
    }

    private void onShot(int fila, int col, JButton cell) {
        // Evita disparar dos veces la misma celda
        if (cell.getText().equals("X") || cell.getText().equals("O")) return;

        boolean hit = rnd.nextBoolean(); // Simulación respuesta del enemigo
        if (hit) {
            cell.setText("X");
            info.append(String.format("Impacto en (%d,%d)\n", fila, col));
            juego.registrarImpacto(fila, col);
        } else {
            cell.setText("O");
            info.append(String.format("Fallo en (%d,%d)\n", fila, col));
            juego.registrarFallo(fila, col);
        }
    }
}
