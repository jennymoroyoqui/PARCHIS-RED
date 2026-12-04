package parchis.persistencia;

/** Estadisticas acumuladas de cada jugador. EstadisticasBO solo conoce esta interfaz. */
public interface IEstadisticaDAO {

    /** Regresa la estadistica del jugador, o null si todavia no tiene. */
    Estadistica buscarPorNombre(String nombre) throws PersistenciaException;

    void agregar(Estadistica estadistica) throws PersistenciaException;

    void actualizar(Estadistica estadistica) throws PersistenciaException;
}
