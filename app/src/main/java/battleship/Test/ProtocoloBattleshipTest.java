package battleship;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ProtocoloBattleshipTest {

    @Test
    void construirMensajeDisparo_formatoCorrecto() {
        String msg = ProtocoloBattleship.construirMensajeDisparo(3, 5);
        assertEquals("DISPARAR|3,5", msg);
    }

    @Test
    void construirMensajeResultado_conTipo() {
        String msg = ProtocoloBattleship.construirMensajeResultado(
                ProtocoloBattleship.HUNDIDO, 1, 2, "DESTRUCTOR");
        assertEquals("HUNDIDO|1,2|DESTRUCTOR", msg);
    }

    @Test
    void construirMensajeResultado_sinTipo() {
        String msg = ProtocoloBattleship.construirMensajeResultado(
                ProtocoloBattleship.FALLO, 4, 4, null);
        assertEquals("FALLO|4,4", msg);
    }

    @Test
    void parsear_disparo_ok() {
        var m = ProtocoloBattleship.parsearMensaje("DISPARAR|7,2");
        assertEquals("DISPARAR", m.comando);
        assertEquals(7, m.x);
        assertEquals(2, m.y);
        assertNull(m.tipoBarco);
    }

    @Test
    void parsear_hundido_ok() {
        var m = ProtocoloBattleship.parsearMensaje("HUNDIDO|0,1|CRUCERO");
        assertEquals("HUNDIDO", m.comando);
        assertEquals(0, m.x);
        assertEquals(1, m.y);
        assertEquals("CRUCERO", m.tipoBarco);
    }

    @Test
    void parsear_invalido_lanza() {
        assertThrows(IllegalArgumentException.class,
                () -> ProtocoloBattleship.parsearMensaje("DISPARAR|X,Y"));
    }
}
