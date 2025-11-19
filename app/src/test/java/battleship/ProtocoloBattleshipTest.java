package battleship;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ProtocoloBattleshipTest {

    @Test
    void construirYParsearDisparo() {
        String mensaje = ProtocoloBattleship.construirMensajeDisparo(3, 5);
        assertEquals("DISPARAR|3,5", mensaje);

        ProtocoloBattleship.Mensaje m = ProtocoloBattleship.parsearMensaje(mensaje);

        assertEquals(ProtocoloBattleship.DISPARAR, m.comando);
        assertEquals(3, m.x);
        assertEquals(5, m.y);
        assertNull(m.tipoBarco);
    }

    @Test
    void construirYParsearHundidoConTipoBarco() {
        String mensaje = ProtocoloBattleship.construirMensajeResultado(
                ProtocoloBattleship.HUNDIDO,
                1, 2,
                "SUBMARINO"
        );

        assertEquals("HUNDIDO|1,2|SUBMARINO", mensaje);

        ProtocoloBattleship.Mensaje m = ProtocoloBattleship.parsearMensaje(mensaje);

        assertEquals(ProtocoloBattleship.HUNDIDO, m.comando);
        assertEquals(1, m.x);
        assertEquals(2, m.y);
        assertEquals("SUBMARINO", m.tipoBarco);
    }

    @Test
    void parsearMensajeVacioLanzaExcepcion() {
        assertThrows(IllegalArgumentException.class,
                () -> ProtocoloBattleship.parsearMensaje("   "));
    }
}
