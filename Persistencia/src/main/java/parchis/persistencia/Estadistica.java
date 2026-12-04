package parchis.persistencia;

/** Entidad: un renglon de la tabla "estadisticas" (acumulado de cada jugador). */
public class Estadistica {

    private int id;
    private String nombre;
    private int partidasJugadas;
    private int partidasGanadas;
    private int partidasAbandonadas;
    private int fichasComidas;

    public Estadistica() {
    }

    public Estadistica(String nombre) {
        this.nombre = nombre;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public int getPartidasJugadas() {
        return partidasJugadas;
    }

    public void setPartidasJugadas(int partidasJugadas) {
        this.partidasJugadas = partidasJugadas;
    }

    public int getPartidasGanadas() {
        return partidasGanadas;
    }

    public void setPartidasGanadas(int partidasGanadas) {
        this.partidasGanadas = partidasGanadas;
    }

    public int getPartidasAbandonadas() {
        return partidasAbandonadas;
    }

    public void setPartidasAbandonadas(int partidasAbandonadas) {
        this.partidasAbandonadas = partidasAbandonadas;
    }

    public int getFichasComidas() {
        return fichasComidas;
    }

    public void setFichasComidas(int fichasComidas) {
        this.fichasComidas = fichasComidas;
    }
}
