package battleship;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class JuegoBattleshipTest {

    @Test
    void alInicioNoSeHaDisparadoEnUnaPosicion() {
        JuegoBattleship juego = new JuegoBattleship();
        assertFalse(juego.yaDisparado(0, 0));
    }

    @Test
    void registrarImpactoMarcaPosicionComoDisparada() {
        JuegoBattleship juego = new JuegoBattleship();

        assertFalse(juego.yaDisparado(2, 3));
        juego.registrarImpacto(2, 3);
        assertTrue(juego.yaDisparado(2, 3));
    }

    @Test
    void registrarFalloMarcaPosicionComoDisparada() {
        JuegoBattleship juego = new JuegoBattleship();

        assertFalse(juego.yaDisparado(5, 5));
        juego.registrarFallo(5, 5);
        assertTrue(juego.yaDisparado(5, 5));
    }

    @Test
    void recibirDisparoEnAguaDevuelveFalseYNoPermiteRepetir() {
        JuegoBattleship juego = new JuegoBattleship();

        boolean resultado1 = juego.recibirDisparo(0, 0);
        assertFalse(resultado1);

        boolean resultado2 = juego.recibirDisparo(0, 0);
        assertFalse(resultado2);
    }

    @Test
    void todosBarcosHundidosEsFalseAlInicio() {
        JuegoBattleship juego = new JuegoBattleship();
        assertFalse(juego.todosBarcosHundidos());
    }
}
