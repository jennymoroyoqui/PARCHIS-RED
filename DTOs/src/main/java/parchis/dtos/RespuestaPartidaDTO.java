package parchis.dtos;

import java.io.Serializable;

/** Lo que el ServidorPartida le contesta a un jugador despues de una peticion. */
public class RespuestaPartidaDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private final boolean exito;
    private final String error;
    private final PartidaDTO partida;

    private RespuestaPartidaDTO(boolean exito, String error, PartidaDTO partida) {
        this.exito = exito;
        this.error = error;
        this.partida = partida;
    }

    public static RespuestaPartidaDTO exito(PartidaDTO partida) {
        return new RespuestaPartidaDTO(true, null, partida);
    }

    public static RespuestaPartidaDTO error(String mensaje) {
        return new RespuestaPartidaDTO(false, mensaje, null);
    }

    public boolean isExito() {
        return exito;
    }

    public String getError() {
        return error;
    }

    public PartidaDTO getPartida() {
        return partida;
    }
}
