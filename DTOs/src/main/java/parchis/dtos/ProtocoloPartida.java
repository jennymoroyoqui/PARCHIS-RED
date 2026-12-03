package parchis.dtos;

/**
 * Canales y tipos de mensaje de la partida (CU-02 a CU-05).
 * Los usan la FachadaPartida de cada jugador y el ServidorPartida.
 *
 *   jugador --(partida.peticiones)--> ServidorPartida
 *   ServidorPartida --(cliente.id)--> ese jugador      respuesta
 *   ServidorPartida --(partida.eventos)--> todos       como quedo la partida
 */
public final class ProtocoloPartida {

    public static final String CANAL_PETICIONES = "partida.peticiones";
    public static final String CANAL_EVENTOS = "partida.eventos";
    public static final String PREFIJO_CANAL_CLIENTE = "cliente.";

    // del jugador al servidor
    public static final String UNIRSE = "UNIRSE";
    public static final String LANZAR_DADO = "LANZAR_DADO";
    public static final String MOVER_FICHA = "MOVER_FICHA";
    public static final String ABANDONAR = "ABANDONAR";

    // del servidor a los jugadores
    public static final String RESPUESTA = "RESPUESTA";
    public static final String PARTIDA_ACTUALIZADA = "PARTIDA_ACTUALIZADA";

    private ProtocoloPartida() {
    }
}
