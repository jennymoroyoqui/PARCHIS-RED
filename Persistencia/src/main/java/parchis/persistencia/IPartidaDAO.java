package parchis.persistencia;

/** Registro de las partidas terminadas. */
public interface IPartidaDAO {

    void agregar(RegistroPartida partida) throws PersistenciaException;
}
