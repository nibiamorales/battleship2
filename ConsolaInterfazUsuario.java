package battleship;

import java.util.Scanner;

public class ConsolaInterfazUsuario implements InterfazUsuario {

    private final Scanner scanner = new Scanner(System.in);

    @Override
    public String pedirNombreJugador() {
        System.out.println("=== BATTLESHIP P2P ===");
        System.out.print("Ingresa tu nombre: ");
        return scanner.nextLine();
    }

    @Override
    public int pedirModoConexion() {
        while (true) {
            System.out.println("\nSelecciona modo:");
            System.out.println("1. Crear partida (Servidor)");
            System.out.println("2. Unirse a partida (Cliente)");
            System.out.print("Opción: ");
            String linea = scanner.nextLine();
            if ("1".equals(linea) || "2".equals(linea)) {
                return Integer.parseInt(linea);
            }
            System.out.println("Opción inválida, intenta de nuevo.");
        }
    }

    @Override
    public String pedirDireccionServidor() {
        System.out.print("Ingresa la IP del servidor: ");
        return scanner.nextLine();
    }

    @Override
    public int[] pedirCoordenadasDisparo() {
        while (true) {
            System.out.print("Ingresa coordenadas para disparar (fila,columna 0-9): ");
            String linea = scanner.nextLine();
            String[] partes = linea.split(",");
            if (partes.length != 2) {
                System.out.println("Formato inválido. Usa fila,columna");
                continue;
            }
            try {
                int fila = Integer.parseInt(partes[0].trim());
                int columna = Integer.parseInt(partes[1].trim());
                if (fila >= 0 && fila < 10 && columna >= 0 && columna < 10) {
                    return new int[] { fila, columna };
                } else {
                    System.out.println("Coordenadas fuera de rango (0-9).");
                }
            } catch (NumberFormatException e) {
                System.out.println("Por favor ingresa números válidos.");
            }
        }
    }

    @Override
    public void mostrarTableroPropio(JuegoBattleship juego) {
        juego.mostrarTableroPropio();
    }

    @Override
    public void mostrarTableroEnemigo(JuegoBattleship juego) {
        juego.mostrarTableroEnemigo();
    }

    @Override
    public void mostrarMensaje(String mensaje) {
        System.out.println(mensaje);
    }
}
