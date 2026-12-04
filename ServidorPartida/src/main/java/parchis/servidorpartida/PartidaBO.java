package parchis.servidorpartida;

import java.util.ArrayList;
import java.util.List;
import parchis.dtos.JugadorDTO;
import parchis.dtos.JugadorPartidaDTO;
import parchis.dtos.PartidaDTO;
import parchis.interfaces.partida.PartidaException;

/**
 * Reglas de la partida. Solo existe en el ServidorPartida; los jugadores
 * reciben copias (PartidaDTO).
 *
 * Reglas (las mismas de la Unidad I y del documento de analisis):
 * - Se lanzan dos dados y la ficha avanza la suma.
 * - Una ficha sale de su casa si un dado es 5 o si la suma es 5; al salir avanza lo que sobra.
 * - Si cae donde hay una ficha rival (y no es casilla segura) la rival regresa a su casa
 *   y el jugador gana 20 casillas de premio.
 * - A la meta se entra con el numero exacto y se ganan 10 casillas de premio. Para entrar
 *   tambien se puede usar uno solo de los dados (si no, una ficha a 1 casilla nunca entraria).
 * - Si la suma es par se vuelve a tirar, maximo 3 tiradas seguidas.
 * - Si ninguna ficha se puede mover, pasa el turno.
 * - Gana el primero que mete sus 4 fichas.
 */
public class PartidaBO {

    public static final int PREMIO_COMER = 20;
    public static final int PREMIO_META = 10;
    public static final int MAXIMO_TIRADAS_SEGUIDAS = 3;
    private static final int VALOR_PARA_SALIR = 5;

    private final List<Jugador> jugadores = new ArrayList<>();
    private final Dado dado;
    private final int fichasParaGanar;

    private int turno = 0;
    private int dado1 = 0;
    private int dado2 = 0;
    private String ultimoEnTirar;
    private int porMover = 0;
    private boolean esPremio = false;
    private int tiradasSeguidas = 0;
    private boolean vuelveATirar = false;
    private String mensaje;
    private boolean terminada = false;
    private String ganador;
    private final List<String> posiciones = new ArrayList<>();
    private final List<Jugador> abandonaron = new ArrayList<>();

    /** CU-02: se crea con los jugadores que estaban en la sala, en el orden en que entraron. */
    public PartidaBO(List<JugadorDTO> jugadoresSala, Dado dado, int fichasParaGanar) {
        for (JugadorDTO j : jugadoresSala) {
            jugadores.add(new Jugador(j.getNombre(), j.getAvatar(), j.getColor()));
        }
        this.dado = dado;
        this.fichasParaGanar = fichasParaGanar;
        mensaje = "La partida ha comenzado. Empieza " + jugadores.get(0).getNombre() + ".";
    }

    public boolean tieneJugador(String nombre) {
        return buscar(nombre) != null;
    }

    // CU-03 Lanzar dado y mover ficha

    public void lanzarDado(String nombre) throws PartidaException {
        Jugador jugador = validarTurno(nombre);
        if (porMover > 0) {
            throw new PartidaException("Ya lanzaste los dados, ahora elige una ficha.");
        }
        dado1 = dado.generarValor();
        dado2 = dado.generarValor();
        ultimoEnTirar = jugador.getNombre();
        porMover = dado1 + dado2;
        esPremio = false;
        tiradasSeguidas++;
        vuelveATirar = porMover % 2 == 0 && tiradasSeguidas < MAXIMO_TIRADAS_SEGUIDAS;

        if (fichasQueSePuedenMover(jugador).isEmpty()) {
            mensaje = jugador.getNombre() + " sacó " + dado1 + " y " + dado2 + " y no tiene movimientos.";
            terminarJugada();
        } else {
            mensaje = jugador.getNombre() + " sacó " + dado1 + " y " + dado2 + ".";
        }
    }

    public void moverFicha(String nombre, int numeroFicha) throws PartidaException {
        Jugador jugador = validarTurno(nombre);
        if (porMover == 0) {
            throw new PartidaException("Primero lanza los dados.");
        }
        Ficha ficha = jugador.getFicha(numeroFicha);
        if (ficha == null || !sePuedeMover(ficha)) {
            throw new PartidaException("Esa ficha no se puede mover.");
        }

        int premio = 0;
        if (ficha.estaEnCasa()) {
            ficha.setPosicion(porMover - VALOR_PARA_SALIR);
            mensaje = nombre + " sacó la ficha " + numeroFicha + " de su casa.";
        } else {
            // si la suma se pasa es porque entra a la meta con uno solo de los dados
            ficha.setPosicion(Math.min(ficha.getPosicion() + porMover, PartidaDTO.META));
            mensaje = nombre + " movió la ficha " + numeroFicha + " " + porMover + " casillas.";
            if (ficha.estaEnMeta()) {
                mensaje = nombre + " metió la ficha " + numeroFicha + " a la meta.";
                premio = PREMIO_META;
            }
        }
        if (comerFichas(jugador, ficha)) {
            premio = PREMIO_COMER;
        }

        if (jugador.fichasEnMeta() >= fichasParaGanar) {
            terminar(jugador);
            return;
        }

        if (premio > 0) {
            porMover = premio;
            esPremio = true;
            if (!fichasQueSePuedenMover(jugador).isEmpty()) {
                mensaje += " Gana " + premio + " casillas de premio.";
                return; // el jugador elige con que ficha usar el premio
            }
            mensaje += " No tiene fichas para usar el premio.";
        }
        terminarJugada();
    }

    /** Despues de mover: si salio par vuelve a tirar, si no pasa el turno. */
    private void terminarJugada() {
        if (vuelveATirar) {
            porMover = 0;
            esPremio = false;
            vuelveATirar = false;
            mensaje += " Sacó par, vuelve a tirar.";
        } else {
            pasarTurno();
        }
    }

    /** Regresa a su casa las fichas rivales que estan en la casilla donde cayo la ficha. */
    private boolean comerFichas(Jugador jugador, Ficha ficha) {
        if (!ficha.estaEnRecorrido()) {
            return false;
        }
        int casilla = Tablero.casillaDelTablero(jugador.getColor(), ficha.getPosicion());
        if (Tablero.esSeguro(casilla)) {
            return false;
        }
        boolean comio = false;
        for (Jugador otro : jugadores) {
            if (otro == jugador || otro.isAbandono()) {
                continue;
            }
            for (Ficha rival : otro.getFichas()) {
                if (rival.estaEnRecorrido()
                        && Tablero.casillaDelTablero(otro.getColor(), rival.getPosicion()) == casilla) {
                    rival.mandarACasa();
                    jugador.sumarFichaComida();
                    mensaje = jugador.getNombre() + " se comió una ficha de " + otro.getNombre() + ".";
                    comio = true;
                }
            }
        }
        return comio;
    }

    private boolean sePuedeMover(Ficha ficha) {
        if (ficha.estaEnMeta()) {
            return false;
        }
        if (ficha.estaEnCasa()) {
            boolean hayCinco = dado1 == VALOR_PARA_SALIR || dado2 == VALOR_PARA_SALIR || porMover == VALOR_PARA_SALIR;
            return !esPremio && hayCinco;
        }
        if (ficha.getPosicion() + porMover <= PartidaDTO.META) {
            return true;
        }
        int falta = PartidaDTO.META - ficha.getPosicion();
        return !esPremio && (dado1 == falta || dado2 == falta);
    }

    private List<Integer> fichasQueSePuedenMover(Jugador jugador) {
        List<Integer> lista = new ArrayList<>();
        for (Ficha f : jugador.getFichas()) {
            if (sePuedeMover(f)) {
                lista.add(f.getNumero());
            }
        }
        return lista;
    }

    private void pasarTurno() {
        porMover = 0;
        esPremio = false;
        tiradasSeguidas = 0;
        vuelveATirar = false;
        do {
            turno = (turno + 1) % jugadores.size();
        } while (jugadores.get(turno).isAbandono());
    }

    // CU-04 Abandonar partida

    public void abandonar(String nombre) throws PartidaException {
        Jugador jugador = buscar(nombre);
        if (jugador == null) {
            throw new PartidaException("No estás en esta partida.");
        }
        if (terminada || jugador.isAbandono()) {
            return;
        }
        boolean eraSuTurno = jugadores.get(turno) == jugador;
        jugador.setAbandono(true);
        abandonaron.add(jugador);
        for (Ficha f : jugador.getFichas()) {
            f.mandarACasa();
        }
        mensaje = jugador.getNombre() + " abandonó la partida.";

        List<Jugador> quedan = jugadoresActivos();
        if (quedan.size() == 1) {
            terminar(quedan.get(0));
        } else if (eraSuTurno) {
            pasarTurno();
        }
    }

    // CU-05 Terminar partida

    private void terminar(Jugador jugadorGanador) {
        terminada = true;
        ganador = jugadorGanador.getNombre();
        porMover = 0;
        mensaje = "¡" + ganador + " ganó la partida!";

        posiciones.clear();
        posiciones.add(ganador);
        // los que siguieron jugando: primero el que tiene mas fichas en la meta y luego el que avanzo mas
        List<Jugador> siguieron = new ArrayList<>();
        for (Jugador j : jugadores) {
            if (j != jugadorGanador && !j.isAbandono()) {
                siguieron.add(j);
            }
        }
        siguieron.sort((a, b) -> {
            if (a.fichasEnMeta() != b.fichasEnMeta()) {
                return b.fichasEnMeta() - a.fichasEnMeta();
            }
            return b.avance() - a.avance();
        });
        for (Jugador j : siguieron) {
            posiciones.add(j.getNombre());
        }
        // al final los que abandonaron: el ultimo en irse queda mas arriba
        for (int i = abandonaron.size() - 1; i >= 0; i--) {
            posiciones.add(abandonaron.get(i).getNombre());
        }
    }

    public boolean isTerminada() {
        return terminada;
    }

    public String getGanador() {
        return ganador;
    }

    public List<Jugador> getJugadores() {
        return jugadores;
    }

    public PartidaDTO crearDTO() {
        List<JugadorPartidaDTO> lista = new ArrayList<>();
        for (Jugador j : jugadores) {
            lista.add(j.toDTO());
        }
        Jugador enTurno = jugadores.get(turno);
        List<Integer> movibles = new ArrayList<>();
        if (porMover > 0 && !terminada) {
            movibles = fichasQueSePuedenMover(enTurno);
        }
        return new PartidaDTO(lista, enTurno.getNombre(), ultimoEnTirar, dado1, dado2, porMover, esPremio,
                movibles, mensaje, terminada, ganador, posiciones);
    }

    // apoyo

    private Jugador validarTurno(String nombre) throws PartidaException {
        if (terminada) {
            throw new PartidaException("La partida ya terminó.");
        }
        Jugador jugador = buscar(nombre);
        if (jugador == null) {
            throw new PartidaException("No estás en esta partida.");
        }
        if (jugador.isAbandono()) {
            throw new PartidaException("Ya abandonaste la partida.");
        }
        if (jugadores.get(turno) != jugador) {
            throw new PartidaException("No es tu turno, le toca a " + jugadores.get(turno).getNombre() + ".");
        }
        return jugador;
    }

    private Jugador buscar(String nombre) {
        for (Jugador j : jugadores) {
            if (j.getNombre().equalsIgnoreCase(nombre)) {
                return j;
            }
        }
        return null;
    }

    private List<Jugador> jugadoresActivos() {
        List<Jugador> lista = new ArrayList<>();
        for (Jugador j : jugadores) {
            if (!j.isAbandono()) {
                lista.add(j);
            }
        }
        return lista;
    }
}
