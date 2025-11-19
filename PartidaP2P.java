package battleship;

import java.io.IOException;

public class PartidaP2P {

    public static final int PUERTO = 12345;

    private final JuegoBattleship juego;
    private final Comunicador comunicador;
    private final InterfazUsuario ui;

    private boolean esServidor;
    private String nombreJugador;
    private String nombreOponente;

    public PartidaP2P(JuegoBattleship juego,
                      Comunicador comunicador,
                      InterfazUsuario ui) {
        this.juego = juego;
        this.comunicador = comunicador;
        this.ui = ui;
    }

    public void iniciar() {
        try {
            nombreJugador = ui.pedirNombreJugador();
            configurarModoConexion();
            intercambiarNombres();
            sincronizarInicio();
            juego.colocarBarcosAutomaticamente();
            ui.mostrarMensaje("Tus barcos han sido colocados automáticamente.");
            bucleJuego();
        } catch (IOException e) {
            ui.mostrarMensaje("Error de comunicación: " + e.getMessage());
        } finally {
            try {
                comunicador.cerrar();
            } catch (IOException ignored) {
            }
        }
    }

    private void configurarModoConexion() throws IOException {
        int modo = ui.pedirModoConexion();
        if (modo == 1) {
            esServidor = true;
            ui.mostrarMensaje("Iniciando servidor en puerto " + PUERTO);
            comunicador.iniciarComoServidor(PUERTO);
        } else {
            esServidor = false;
            String ip = ui.pedirDireccionServidor();
            ui.mostrarMensaje("Conectando a " + ip + ":" + PUERTO);
            comunicador.conectarA(ip, PUERTO);
        }
    }

    private void intercambiarNombres() throws IOException {
        if (esServidor) {
            nombreOponente = comunicador.recibir();
            comunicador.enviar(nombreJugador);
        } else {
            comunicador.enviar(nombreJugador);
            nombreOponente = comunicador.recibir();
        }
        ui.mostrarMensaje("Jugando contra: " + nombreOponente);
    }

    private void sincronizarInicio() throws IOException {
        if (esServidor) {
            comunicador.enviar(ProtocoloBattleship.LISTO);
            String resp = comunicador.recibir();
            if (!ProtocoloBattleship.LISTO.equals(resp)) {
                throw new IOException("Handshake inválido: " + resp);
            }
        } else {
            String primero = comunicador.recibir();
            if (!ProtocoloBattleship.LISTO.equals(primero)) {
                throw new IOException("Handshake inválido: " + primero);
            }
            comunicador.enviar(ProtocoloBattleship.LISTO);
        }
        ui.mostrarMensaje("¡Ambos jugadores listos! El juego comienza.");
    }

    private void bucleJuego() throws IOException {
        boolean juegoActivo = true;
        boolean miTurno = esServidor;

        ui.mostrarMensaje(miTurno ? "\n¡Tú comienzas!" : "\nEl oponente comienza...");

        while (juegoActivo) {
            if (miTurno) {
                juegoActivo = turnoLocal();
                if (juegoActivo) miTurno = false;
            } else {
                juegoActivo = turnoRemoto();
                if (juegoActivo) miTurno = true;
            }

            try {
                Thread.sleep(100);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    private boolean turnoLocal() throws IOException {
        ui.mostrarMensaje("\n=== TU TURNO ===");
        ui.mostrarTableroEnemigo(juego);
        ui.mostrarTableroPropio(juego);

        int[] disparo = ui.pedirCoordenadasDisparo();
        comunicador.enviar(ProtocoloBattleship.construirMensajeDisparo(disparo[0], disparo[1]));

        String respuesta = comunicador.recibir();
        if (respuesta == null) {
            ui.mostrarMensaje("El oponente se desconectó.");
            return false;
        }

        ProtocoloBattleship.Mensaje msg = ProtocoloBattleship.parsearMensaje(respuesta);

        switch (msg.comando) {
            case ProtocoloBattleship.IMPACTO:
                juego.registrarImpacto(msg.x, msg.y);
                ui.mostrarMensaje("¡IMPACTO en (" + msg.x + "," + msg.y + ")!");
                return true;

            case ProtocoloBattleship.FALLO:
                juego.registrarFallo(msg.x, msg.y);
                ui.mostrarMensaje("FALLO en (" + msg.x + "," + msg.y + ")");
                return true;

            case ProtocoloBattleship.HUNDIDO:
                juego.registrarImpacto(msg.x, msg.y);
                ui.mostrarMensaje("¡HUNDIDO " + msg.tipoBarco +
                                  " en (" + msg.x + "," + msg.y + ")!");
                return true;

            case ProtocoloBattleship.JUEGO_TERMINADO:
                ui.mostrarMensaje("¡FELICIDADES! ¡HAS GANADO!");
                return false;

            default:
                ui.mostrarMensaje("Respuesta inesperada: " + respuesta);
                return true;
        }
    }

    private boolean turnoRemoto() throws IOException {
        ui.mostrarMensaje("\n=== TURNO DEL OPONENTE ===");
        ui.mostrarMensaje("Esperando disparo del oponente...");

        String entrada = comunicador.recibir();
        if (entrada == null) {
            ui.mostrarMensaje("El oponente se desconectó.");
            return false;
        }

        ProtocoloBattleship.Mensaje msg = ProtocoloBattleship.parsearMensaje(entrada);

        if (ProtocoloBattleship.DISPARAR.equals(msg.comando)) {
            boolean impacto = juego.recibirDisparo(msg.x, msg.y);

            if (impacto) {
                String tipoBarco = juego.obtenerTipoBarcoEn(msg.x, msg.y);

                if ("DESCONOCIDO".equals(tipoBarco)) {
                    comunicador.enviar(ProtocoloBattleship.construirMensajeResultado(
                            ProtocoloBattleship.IMPACTO, msg.x, msg.y, null));
                    ui.mostrarMensaje("El oponente impactó en (" + msg.x + "," + msg.y + ")");
                } else if (juego.estaBarcoHundido(tipoBarco)) {
                    comunicador.enviar(ProtocoloBattleship.construirMensajeResultado(
                            ProtocoloBattleship.HUNDIDO, msg.x, msg.y, tipoBarco));

                    if (juego.todosBarcosHundidos()) {
                        comunicador.enviar(ProtocoloBattleship.JUEGO_TERMINADO);
                        ui.mostrarMensaje("El oponente hundió tu " + tipoBarco);
                        ui.mostrarMensaje("¡HAS PERDIDO!");
                        return false;
                    } else {
                        ui.mostrarMensaje("El oponente hundió tu " + tipoBarco +
                                          " en (" + msg.x + "," + msg.y + ")");
                    }
                } else {
                    comunicador.enviar(ProtocoloBattleship.construirMensajeResultado(
                            ProtocoloBattleship.IMPACTO, msg.x, msg.y, null));
                    ui.mostrarMensaje("El oponente impactó en (" + msg.x + "," + msg.y + ")");
                }
            } else {
                comunicador.enviar(ProtocoloBattleship.construirMensajeResultado(
                        ProtocoloBattleship.FALLO, msg.x, msg.y, null));
                ui.mostrarMensaje("El oponente falló en (" + msg.x + "," + msg.y + ")");
            }
        }

        ui.mostrarTableroPropio(juego);
        return true;
    }
}
