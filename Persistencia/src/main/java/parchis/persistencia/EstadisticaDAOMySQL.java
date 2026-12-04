package parchis.persistencia;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/** DAO de estadisticas para MySQL. */
public class EstadisticaDAOMySQL implements IEstadisticaDAO {

    @Override
    public Estadistica buscarPorNombre(String nombre) throws PersistenciaException {
        String sql = "SELECT id, nombre, partidas_jugadas, partidas_ganadas, partidas_abandonadas, fichas_comidas "
                + "FROM estadisticas WHERE nombre = ?";
        try (Connection con = ConexionBD.obtenerConexion();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, nombre);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                Estadistica e = new Estadistica(rs.getString("nombre"));
                e.setId(rs.getInt("id"));
                e.setPartidasJugadas(rs.getInt("partidas_jugadas"));
                e.setPartidasGanadas(rs.getInt("partidas_ganadas"));
                e.setPartidasAbandonadas(rs.getInt("partidas_abandonadas"));
                e.setFichasComidas(rs.getInt("fichas_comidas"));
                return e;
            }
        } catch (SQLException ex) {
            throw new PersistenciaException("No se pudo buscar la estadistica: " + ex.getMessage(), ex);
        }
    }

    @Override
    public void agregar(Estadistica e) throws PersistenciaException {
        String sql = "INSERT INTO estadisticas (nombre, partidas_jugadas, partidas_ganadas, partidas_abandonadas, fichas_comidas) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (Connection con = ConexionBD.obtenerConexion();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, e.getNombre());
            ps.setInt(2, e.getPartidasJugadas());
            ps.setInt(3, e.getPartidasGanadas());
            ps.setInt(4, e.getPartidasAbandonadas());
            ps.setInt(5, e.getFichasComidas());
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw new PersistenciaException("No se pudo agregar la estadistica: " + ex.getMessage(), ex);
        }
    }

    @Override
    public void actualizar(Estadistica e) throws PersistenciaException {
        String sql = "UPDATE estadisticas SET partidas_jugadas = ?, partidas_ganadas = ?, partidas_abandonadas = ?, "
                + "fichas_comidas = ? WHERE nombre = ?";
        try (Connection con = ConexionBD.obtenerConexion();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, e.getPartidasJugadas());
            ps.setInt(2, e.getPartidasGanadas());
            ps.setInt(3, e.getPartidasAbandonadas());
            ps.setInt(4, e.getFichasComidas());
            ps.setString(5, e.getNombre());
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw new PersistenciaException("No se pudo actualizar la estadistica: " + ex.getMessage(), ex);
        }
    }
}
