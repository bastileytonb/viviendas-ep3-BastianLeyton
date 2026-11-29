package cl.duoc.viviendas.dao;

import cl.duoc.viviendas.conexion.ConexionBD;
import cl.duoc.viviendas.model.Casa;
import cl.duoc.viviendas.model.Departamento;
import cl.duoc.viviendas.model.Vivienda;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class ViviendaDAOImpl implements ViviendaDAO {

    @Override
    public List<Vivienda> obtenerTodos() throws PersistenciaException {
        List<Vivienda> lista = new ArrayList<>();
        try {
            Connection con = ConexionBD.getConnection();
            PreparedStatement ps = con.prepareStatement(
                    "SELECT * FROM vivienda ORDER BY id");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Vivienda v;
                if (rs.getInt("id_tipo") == 1) {
                    v = new Departamento(rs.getString("codigo"), rs.getDouble("superficie"),
                            rs.getInt("habitaciones"), rs.getInt("piso"),
                            rs.getBoolean("gasto_comun_al_dia"), false);
                } else {
                    v = new Casa(rs.getString("codigo"), rs.getDouble("superficie"),
                            rs.getInt("habitaciones"), rs.getBoolean("patio"));
                }
                v.setId(rs.getInt("id"));
                lista.add(v);
            }
            rs.close();
            ps.close();
            con.close();
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudieron obtener las viviendas.", e);
        }
        return lista;
    }

    @Override
    public void insertar(Vivienda vivienda) throws PersistenciaException {
        try {
            Connection con = ConexionBD.getConnection();
            PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO vivienda (id_tipo, codigo, superficie, habitaciones, piso, "
                    + "gasto_comun_al_dia, estacionamiento, patio) VALUES (?, ?, ?, ?, ?, ?, ?, ?)");
            ps.setString(2, vivienda.getCodigo());
            ps.setDouble(3, vivienda.getSuperficie());
            ps.setInt(4, vivienda.getHabitaciones());
            if (vivienda instanceof Departamento d) {
                ps.setInt(1, 1);
                ps.setInt(5, d.getPiso());
                ps.setBoolean(6, d.isGastoComunAlDia());
                ps.setBoolean(7, d.isEstacionamiento());
                ps.setNull(8, Types.BOOLEAN);
            } else {
                Casa c = (Casa) vivienda;
                ps.setInt(1, 2);
                ps.setNull(5, Types.INTEGER);
                ps.setNull(6, Types.BOOLEAN);
                ps.setNull(7, Types.BOOLEAN);
                ps.setBoolean(8, c.isPatio());
            }
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("Error en la base de datos.", e);
        }
    }

    @Override
    public void actualizar(Vivienda vivienda) throws PersistenciaException {
        String sql = "UPDATE vivienda SET codigo = ?, superficie = ?, habitaciones = ? WHERE id = ?";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, vivienda.getCodigo());
            ps.setDouble(2, vivienda.getSuperficie());
            ps.setInt(3, vivienda.getHabitaciones());
            ps.setInt(4, vivienda.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo actualizar la vivienda.", e);
        }
    }

    @Override
    public void eliminar(int id) throws PersistenciaException {
        try {
            Connection con = ConexionBD.getConnection();
            Statement st = con.createStatement();
            st.executeUpdate("DELETE FROM vivienda WHERE id = " + id);
            st.close();
            con.close();
        } catch (SQLException e) {
            throw new PersistenciaException("Error en la base de datos.", e);
        }
    }
}
