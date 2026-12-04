package parchis.persistencia;

/** Entidad: un renglon de la tabla "partidas" (cada partida que se termino). */
public class RegistroPartida {

    private int id;
    private String ganador;
    private int numeroJugadores;

    public RegistroPartida() {
    }

    public RegistroPartida(String ganador, int numeroJugadores) {
        this.ganador = ganador;
        this.numeroJugadores = numeroJugadores;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getGanador() {
        return ganador;
    }

    public void setGanador(String ganador) {
        this.ganador = ganador;
    }

    public int getNumeroJugadores() {
        return numeroJugadores;
    }

    public void setNumeroJugadores(int numeroJugadores) {
        this.numeroJugadores = numeroJugadores;
    }
}
