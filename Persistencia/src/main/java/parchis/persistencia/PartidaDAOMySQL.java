package parchis.persistencia;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

/** DAO de partidas terminadas para MySQL. */
public class PartidaDAOMySQL implements IPartidaDAO {

    @Override
    public void agregar(RegistroPartida partida) throws PersistenciaException {
        String sql = "INSERT INTO partidas (ganador, numero_jugadores) VALUES (?, ?)";
        try (Connection con = ConexionBD.obtenerConexion();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, partida.getGanador());
            ps.setInt(2, partida.getNumeroJugadores());
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw new PersistenciaException("No se pudo registrar la partida: " + ex.getMessage(), ex);
        }
    }
}
