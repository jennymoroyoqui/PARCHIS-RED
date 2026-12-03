package parchis.dtos;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * Como esta la partida en un momento dado. El servidor la manda a todos
 * los jugadores cada vez que alguien lanza los dados, mueve o abandona.
 *
 * Posiciones de una ficha (contadas desde su casilla de salida):
 *   -1        en su casa
 *   0 a 63    en el recorrido (0 es su casilla de salida)
 *   64 a 70   en el pasillo de su color
 *   71        en la meta
 */
public class PartidaDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    public static final int EN_CASA = -1;
    public static final int ULTIMA_DEL_RECORRIDO = 63;
    public static final int META = 71;
    public static final int FICHAS_POR_JUGADOR = 4;

    private final List<JugadorPartidaDTO> jugadores;
    private final String turno;
    private final String ultimoEnTirar;
    private final int dado1;
    private final int dado2;
    private final int porMover;
    private final boolean premio;
    private final List<Integer> fichasMovibles;
    private final String mensaje;
    private final boolean terminada;
    private final String ganador;
    private final List<String> posiciones;

    public PartidaDTO(List<JugadorPartidaDTO> jugadores, String turno, String ultimoEnTirar,
            int dado1, int dado2, int porMover, boolean premio, List<Integer> fichasMovibles,
            String mensaje, boolean terminada, String ganador, List<String> posiciones) {
        this.jugadores = new ArrayList<>(jugadores);
        this.turno = turno;
        this.ultimoEnTirar = ultimoEnTirar;
        this.dado1 = dado1;
        this.dado2 = dado2;
        this.porMover = porMover;
        this.premio = premio;
        this.fichasMovibles = new ArrayList<>(fichasMovibles);
        this.mensaje = mensaje;
        this.terminada = terminada;
        this.ganador = ganador;
        this.posiciones = new ArrayList<>(posiciones);
    }

    public List<JugadorPartidaDTO> getJugadores() {
        return jugadores;
    }

    public JugadorPartidaDTO getJugador(String nombre) {
        for (JugadorPartidaDTO j : jugadores) {
            if (j.getNombre().equalsIgnoreCase(nombre)) {
                return j;
            }
        }
        return null;
    }

    /** Nombre del jugador que tiene el turno. */
    public String getTurno() {
        return turno;
    }

    /** Quien lanzo los dados la ultima vez (sus dados se dibujan con el valor). */
    public String getUltimoEnTirar() {
        return ultimoEnTirar;
    }

    public int getDado1() {
        return dado1;
    }

    public int getDado2() {
        return dado2;
    }

    /**
     * Casillas que le faltan por mover al jugador del turno: la suma de los dados
     * o un premio (20 o 10). Si es 0, lo que sigue es lanzar los dados.
     */
    public int getPorMover() {
        return porMover;
    }

    /** true si lo que se va a mover es un premio y no los dados. */
    public boolean isPremio() {
        return premio;
    }

    /** Numeros (1 a 4) de las fichas que el jugador del turno puede mover ahorita. */
    public List<Integer> getFichasMovibles() {
        return fichasMovibles;
    }

    public String getMensaje() {
        return mensaje;
    }

    public boolean isTerminada() {
        return terminada;
    }

    public String getGanador() {
        return ganador;
    }

    /** Nombres en el orden en que quedaron (el primero es el ganador). */
    public List<String> getPosiciones() {
        return posiciones;
    }
}
