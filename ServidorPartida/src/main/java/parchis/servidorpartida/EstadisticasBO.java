package parchis.servidorpartida;

import parchis.persistencia.Estadistica;
import parchis.persistencia.FabricaDAO;
import parchis.persistencia.IEstadisticaDAO;
import parchis.persistencia.IPartidaDAO;
import parchis.persistencia.PersistenciaException;
import parchis.persistencia.RegistroPartida;

/**
 * CU-05: al terminar la partida guarda en MySQL las estadisticas de cada jugador
 * y un registro de la partida. Usa los DAO solo por sus interfaces.
 */
public class EstadisticasBO {

    private final IEstadisticaDAO estadisticaDAO;
    private final IPartidaDAO partidaDAO;

    public EstadisticasBO() {
        this.estadisticaDAO = FabricaDAO.crearEstadisticaDAO();
        this.partidaDAO = FabricaDAO.crearPartidaDAO();
    }

    /** Si MySQL falla se avisa en la consola, pero los jugadores si ven quien gano. */
    public void registrarPartida(PartidaBO partida) {
        try {
            for (Jugador j : partida.getJugadores()) {
                Estadistica e = estadisticaDAO.buscarPorNombre(j.getNombre());
                boolean esNueva = e == null;
                if (esNueva) {
                    e = new Estadistica(j.getNombre());
                }
                e.setPartidasJugadas(e.getPartidasJugadas() + 1);
                if (j.getNombre().equals(partida.getGanador())) {
                    e.setPartidasGanadas(e.getPartidasGanadas() + 1);
                }
                if (j.isAbandono()) {
                    e.setPartidasAbandonadas(e.getPartidasAbandonadas() + 1);
                }
                e.setFichasComidas(e.getFichasComidas() + j.getFichasComidas());
                if (esNueva) {
                    estadisticaDAO.agregar(e);
                } else {
                    estadisticaDAO.actualizar(e);
                }
            }
            partidaDAO.agregar(new RegistroPartida(partida.getGanador(), partida.getJugadores().size()));
            System.out.println("[EstadisticasBO] Estadisticas de la partida guardadas en MySQL");
        } catch (PersistenciaException ex) {
            System.out.println("[EstadisticasBO] ERROR de base de datos: " + ex.getMessage());
        }
    }
}
