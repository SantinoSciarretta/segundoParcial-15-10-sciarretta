package edu.usal.jdbc.dao.implementaciones;

import edu.usal.jdbc.dao.interfaces.RecorridoDAOInterface;
import edu.usal.jdbc.dominio.Ciudad;
import edu.usal.jdbc.dominio.Recorrido;
import edu.usal.jdbc.util.MySQLConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class RecorridoDAOImplement implements RecorridoDAOInterface {

    // Conexión inyectada desde la capa Servicio (una por transacción)
    private Connection conn;

    // Permite inyectar la conexión que controlará el Servicio
    public void setConnection(Connection conn) {
        this.conn = conn;
    }

    // Espera que la capa de servicio realice el setConnection. Devuelve la conexion inyectada, sino SQLException
    public Connection getConnection() throws SQLException {
        if (this.conn == null) {
            throw new SQLException("Connection no inyectada");
        } else {
            return this.conn;
        }
    }

    @Override
    public Recorrido buscarPorId(Integer id) {
        // Busca un recorrido por su id (devuelve null si no existe)
        final String SQL = "SELECT id, id_origen, id_destino, km FROM recorrido WHERE id=?";
        Recorrido r = null;
        try (PreparedStatement ps = getConnection().prepareStatement(SQL)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                // Mapeo simple de campos a entidad Recorrido (ciudades sólo con id)
                if (rs.next()) {
                    r = new Recorrido();
                    r.setId(rs.getInt("id"));

                    Ciudad origen = new Ciudad();
                    origen.setId(rs.getInt("id_origen"));
                    r.setOrigen(origen);

                    Ciudad destino = new Ciudad();
                    destino.setId(rs.getInt("id_destino"));
                    r.setDestino(destino);

                    r.setKm(rs.getInt("km"));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return r;
    }

    @Override
    public Recorrido buscarPorCiudades(Integer idOrigen, Integer idDestino) {
        // Busca un recorrido por ids de ciudad origen/destino exactos
        final String SQL = "SELECT id, id_origen, id_destino, km FROM recorrido WHERE id_origen=? AND id_destino=?";
        Recorrido r = null;
        try (PreparedStatement ps = getConnection().prepareStatement(SQL)) {

            ps.setInt(1, idOrigen);
            ps.setInt(2, idDestino);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    r = new Recorrido();
                    r.setId(rs.getInt("id"));

                    Ciudad origen = new Ciudad();
                    origen.setId(rs.getInt("id_origen"));
                    r.setOrigen(origen);

                    Ciudad destino = new Ciudad();
                    destino.setId(rs.getInt("id_destino"));
                    r.setDestino(destino);

                    r.setKm(rs.getInt("km"));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return r;
    }

    @Override
    public List<Recorrido> listarPorOrigen(Integer idOrigen) {
        // Lista recorridos filtrando por ciudad origen
        final String SQL = "SELECT id, id_origen, id_destino, km FROM recorrido WHERE id_origen=?";
        List<Recorrido> recorridos = new ArrayList<>();
        try (PreparedStatement ps = getConnection().prepareStatement(SQL)) {

            ps.setInt(1, idOrigen);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Recorrido r = new Recorrido();
                    r.setId(rs.getInt("id"));

                    Ciudad origen = new Ciudad();
                    origen.setId(rs.getInt("id_origen"));
                    r.setOrigen(origen);

                    Ciudad destino = new Ciudad();
                    destino.setId(rs.getInt("id_destino"));
                    r.setDestino(destino);

                    r.setKm(rs.getInt("km"));
                    recorridos.add(r);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return recorridos;
    }

    @Override
    public List<Recorrido> listar() {
        // Lista todos los recorridos existentes
        final String SQL = "SELECT id, id_origen, id_destino, km FROM recorrido";
        List<Recorrido> recorridos = new ArrayList<>();
        try (Statement st = getConnection().createStatement();
             ResultSet rs = st.executeQuery(SQL)) {

            while (rs.next()) {
                Recorrido r = new Recorrido();
                r.setId(rs.getInt("id"));

                Ciudad origen = new Ciudad();
                origen.setId(rs.getInt("id_origen"));
                r.setOrigen(origen);

                Ciudad destino = new Ciudad();
                destino.setId(rs.getInt("id_destino"));
                r.setDestino(destino);

                r.setKm(rs.getInt("km"));
                recorridos.add(r);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return recorridos;
    }
}
