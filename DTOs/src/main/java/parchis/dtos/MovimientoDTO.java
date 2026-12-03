package parchis.dtos;

import java.io.Serializable;

/** El jugador eligio que ficha mover. */
public class MovimientoDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private final String nombreJugador;
    private final int numeroFicha;

    public MovimientoDTO(String nombreJugador, int numeroFicha) {
        this.nombreJugador = nombreJugador;
        this.numeroFicha = numeroFicha;
    }

    public String getNombreJugador() {
        return nombreJugador;
    }

    public int getNumeroFicha() {
        return numeroFicha;
    }
}
