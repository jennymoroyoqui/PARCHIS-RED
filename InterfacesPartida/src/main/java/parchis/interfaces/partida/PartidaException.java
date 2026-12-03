package parchis.interfaces.partida;

/** Error de la partida. El mensaje se le muestra tal cual al jugador. */
public class PartidaException extends Exception {

    private static final long serialVersionUID = 1L;

    public PartidaException(String mensaje) {
        super(mensaje);
    }
}
