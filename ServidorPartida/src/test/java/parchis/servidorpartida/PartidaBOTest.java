package parchis.servidorpartida;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import org.junit.jupiter.api.Test;
import parchis.dtos.ColorFicha;
import parchis.dtos.JugadorDTO;
import parchis.dtos.PartidaDTO;
import parchis.interfaces.partida.PartidaException;

/**
 * Pruebas de las reglas (CU-02 a CU-05) sin red ni base de datos.
 * Se usa un dado "cargado" para saber que va a salir.
 */
class PartidaBOTest {

    /** Dado que regresa los valores que le pasamos, en orden. */
    static class DadoCargado extends Dado {

        private final LinkedList<Integer> valores = new LinkedList<>();

        void cargar(int... v) {
            for (int x : v) {
                valores.add(x);
            }
        }

        @Override
        public int generarValor() {
            return valores.removeFirst();
        }
    }

    private DadoCargado dado;

    private PartidaBO crearPartida(int fichasParaGanar, String... nombres) {
        ColorFicha[] colores = {ColorFicha.AMARILLO, ColorFicha.VERDE, ColorFicha.AZUL, ColorFicha.ROJO};
        List<JugadorDTO> sala = new ArrayList<>();
        for (int i = 0; i < nombres.length; i++) {
            sala.add(new JugadorDTO(nombres[i], "Ninja", colores[i], true));
        }
        dado = new DadoCargado();
        return new PartidaBO(sala, dado, fichasParaGanar);
    }

    private Ficha ficha(PartidaBO partida, int jugador, int numero) {
        return partida.getJugadores().get(jugador).getFicha(numero);
    }

    // CU-02

    @Test
    void alIniciarTodasLasFichasEstanEnCasaYEmpiezaElPrimero() {
        PartidaBO partida = crearPartida(4, "Ana", "Beto");
        PartidaDTO dto = partida.crearDTO();

        assertEquals("Ana", dto.getTurno());
        assertEquals(2, dto.getJugadores().size());
        for (int n = 1; n <= 4; n++) {
            assertEquals(PartidaDTO.EN_CASA, dto.getJugador("Beto").getPosicionFicha(n));
        }
    }

    // CU-03

    @Test
    void conUnCincoSaleLaFichaYAvanzaLoQueSobra() throws PartidaException {
        PartidaBO partida = crearPartida(4, "Ana", "Beto");
        dado.cargar(5, 2);
        partida.lanzarDado("Ana");
        assertEquals(List.of(1, 2, 3, 4), partida.crearDTO().getFichasMovibles());

        partida.moverFicha("Ana", 1);

        assertEquals(2, ficha(partida, 0, 1).getPosicion());
        assertEquals("Beto", partida.crearDTO().getTurno());   // 7 es non, pasa el turno
    }

    @Test
    void sinCincoNoSePuedeSacarFichaYPasaElTurno() throws PartidaException {
        PartidaBO partida = crearPartida(4, "Ana", "Beto");
        dado.cargar(1, 2);
        partida.lanzarDado("Ana");

        assertEquals("Beto", partida.crearDTO().getTurno());
        assertThrows(PartidaException.class, () -> partida.moverFicha("Ana", 1));
    }

    @Test
    void noSePuedeTirarSiNoEsTuTurno() {
        PartidaBO partida = crearPartida(4, "Ana", "Beto");
        PartidaException e = assertThrows(PartidaException.class, () -> partida.lanzarDado("Beto"));
        assertEquals("No es tu turno, le toca a Ana.", e.getMessage());
    }

    @Test
    void conParVuelveATirarHastaTresVeces() throws PartidaException {
        PartidaBO partida = crearPartida(4, "Ana", "Beto");
        ficha(partida, 0, 1).setPosicion(0);

        dado.cargar(2, 2, 3, 3, 1, 1);
        partida.lanzarDado("Ana");
        partida.moverFicha("Ana", 1);
        assertEquals("Ana", partida.crearDTO().getTurno());
        partida.lanzarDado("Ana");
        partida.moverFicha("Ana", 1);
        assertEquals("Ana", partida.crearDTO().getTurno());
        partida.lanzarDado("Ana");
        partida.moverFicha("Ana", 1);

        assertEquals(12, ficha(partida, 0, 1).getPosicion());
        assertEquals("Beto", partida.crearDTO().getTurno());   // la tercera ya no da otra tirada
    }

    @Test
    void alComerUnaFichaLaRivalRegresaASuCasaYHayPremio() throws PartidaException {
        PartidaBO partida = crearPartida(4, "Ana", "Beto");
        ficha(partida, 0, 1).setPosicion(0);    // amarillo: casilla 13
        ficha(partida, 1, 1).setPosicion(54);   // verde: (30 + 54) % 68 = casilla 16

        dado.cargar(1, 2);
        partida.lanzarDado("Ana");
        partida.moverFicha("Ana", 1);           // llega a la casilla 16

        assertTrue(ficha(partida, 1, 1).estaEnCasa());
        PartidaDTO dto = partida.crearDTO();
        assertTrue(dto.isPremio());
        assertEquals(PartidaBO.PREMIO_COMER, dto.getPorMover());
        assertEquals(1, dto.getJugador("Ana").getFichasComidas());

        partida.moverFicha("Ana", 1);           // usa el premio
        assertEquals(23, ficha(partida, 0, 1).getPosicion());
        assertEquals("Beto", partida.crearDTO().getTurno());
    }

    @Test
    void enCasillaSeguraNoSeCome() throws PartidaException {
        PartidaBO partida = crearPartida(4, "Ana", "Beto");
        ficha(partida, 0, 1).setPosicion(4);    // amarillo: casilla 17
        ficha(partida, 1, 1).setPosicion(58);   // verde: casilla 20, que es segura

        dado.cargar(1, 2);
        partida.lanzarDado("Ana");
        partida.moverFicha("Ana", 1);

        assertEquals(58, ficha(partida, 1, 1).getPosicion());
        assertFalse(partida.crearDTO().isPremio());
    }

    @Test
    void aLaMetaSeEntraConElNumeroExacto() throws PartidaException {
        PartidaBO partida = crearPartida(4, "Ana", "Beto");
        ficha(partida, 0, 1).setPosicion(69);   // le faltan 2

        dado.cargar(3, 4);
        partida.lanzarDado("Ana");              // saca 7 y ningun dado es 2: se pasaria
        assertTrue(partida.crearDTO().getFichasMovibles().isEmpty());
        assertEquals("Beto", partida.crearDTO().getTurno());
    }

    @Test
    void aLaMetaSePuedeEntrarConUnSoloDado() throws PartidaException {
        PartidaBO partida = crearPartida(4, "Ana", "Beto");
        ficha(partida, 0, 1).setPosicion(70);   // le falta 1

        dado.cargar(1, 2);
        partida.lanzarDado("Ana");
        assertEquals(List.of(1), partida.crearDTO().getFichasMovibles());
        partida.moverFicha("Ana", 1);

        assertTrue(ficha(partida, 0, 1).estaEnMeta());
    }

    @Test
    void alLlegarALaMetaGanaDiezDePremio() throws PartidaException {
        PartidaBO partida = crearPartida(4, "Ana", "Beto");
        ficha(partida, 0, 1).setPosicion(68);
        ficha(partida, 0, 2).setPosicion(10);

        dado.cargar(1, 2);
        partida.lanzarDado("Ana");
        partida.moverFicha("Ana", 1);

        assertTrue(ficha(partida, 0, 1).estaEnMeta());
        assertEquals(PartidaBO.PREMIO_META, partida.crearDTO().getPorMover());
        assertEquals(List.of(2), partida.crearDTO().getFichasMovibles());
    }

    // CU-04

    @Test
    void alAbandonarSusFichasRegresanYSeLeSaltaElTurno() throws PartidaException {
        PartidaBO partida = crearPartida(4, "Ana", "Beto", "Caro");
        ficha(partida, 1, 1).setPosicion(20);

        partida.abandonar("Beto");
        assertTrue(ficha(partida, 1, 1).estaEnCasa());
        assertTrue(partida.crearDTO().getJugador("Beto").isAbandono());

        dado.cargar(1, 2);
        partida.lanzarDado("Ana");
        assertEquals("Caro", partida.crearDTO().getTurno());
    }

    @Test
    void siSoloQuedaUnJugadorEseGana() throws PartidaException {
        PartidaBO partida = crearPartida(4, "Ana", "Beto");
        partida.abandonar("Ana");

        assertTrue(partida.isTerminada());
        assertEquals("Beto", partida.getGanador());
        assertEquals(List.of("Beto", "Ana"), partida.crearDTO().getPosiciones());
    }

    @Test
    void elUltimoEnAbandonarQuedaEnMejorLugar() throws PartidaException {
        PartidaBO partida = crearPartida(4, "Ana", "Beto", "Caro");
        partida.abandonar("Beto");
        partida.abandonar("Caro");

        assertEquals("Ana", partida.getGanador());
        assertEquals(List.of("Ana", "Caro", "Beto"), partida.crearDTO().getPosiciones());
    }

    // CU-05

    @Test
    void ganaElQueMeteSusFichas() throws PartidaException {
        PartidaBO partida = crearPartida(1, "Ana", "Beto", "Caro");
        ficha(partida, 0, 1).setPosicion(69);
        ficha(partida, 2, 1).setPosicion(30);

        dado.cargar(1, 1);
        partida.lanzarDado("Ana");
        partida.moverFicha("Ana", 1);

        PartidaDTO dto = partida.crearDTO();
        assertTrue(dto.isTerminada());
        assertEquals("Ana", dto.getGanador());
        assertEquals(List.of("Ana", "Caro", "Beto"), dto.getPosiciones());
        assertThrows(PartidaException.class, () -> partida.lanzarDado("Beto"));
    }
}
