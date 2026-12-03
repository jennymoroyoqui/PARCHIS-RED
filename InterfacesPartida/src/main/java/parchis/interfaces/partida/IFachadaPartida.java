package parchis.interfaces.partida;

import parchis.dtos.PartidaDTO;

/**
 * Fachada del subsistema Partida. ControlPartida solo conoce esta interfaz;
 * la implementacion (FachadaPartida) la crea la fabrica.
 */
public interface IFachadaPartida {

    /** CU-02: el jugador entra al tablero de la partida que acaba de empezar. */
    PartidaDTO unirse(String nombreJugador) throws PartidaException;

    /** CU-03: el jugador del turno lanza el dado. */
    void lanzarDado(String nombreJugador) throws PartidaException;

    /** CU-03: el jugador del turno mueve una de sus fichas (1 a 4). */
    void moverFicha(String nombreJugador, int numeroFicha) throws PartidaException;

    /** CU-04: el jugador deja la partida. */
    void abandonar(String nombreJugador) throws PartidaException;

    void agregarObservador(IObservadorPartida observador);

    /** Cierra la conexion cuando el jugador ya salio de la partida. */
    void desconectar();
}
