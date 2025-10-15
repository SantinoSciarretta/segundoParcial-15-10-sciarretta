package edu.usal.jdbc.dao.implementaciones;

import edu.usal.jdbc.dao.interfaces.CiudadDAOInterface;
import edu.usal.jdbc.dominio.Ciudad;
import edu.usal.jdbc.util.MySQLConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CiudadDAOImplement implements CiudadDAOInterface {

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
    public Ciudad buscarPorId(Integer id) {
        // Búsqueda por id con PreparedStatement
        String sql = "SELECT * FROM ciudad WHERE id=?";
        Ciudad ciudad = null;
        try (PreparedStatement ps = getConnection().prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            // Si hay resultado lo Instanciamos como objeto Ciudad y cargamos sus datos
            if (rs.next()) {
                ciudad = new Ciudad();
                ciudad.setId(rs.getInt("id"));
                ciudad.setNombre(rs.getString("nombre"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        // Devuelve null si no encontro
        return ciudad;
    }

    @Override
    public Ciudad buscarPorNombre(String nombre) {
        // Búsqueda por nombre exacto
        String sql = "SELECT * FROM ciudad WHERE nombre=?";
        Ciudad ciudad = null;
        try (PreparedStatement ps = getConnection().prepareStatement(sql)){
            ps.setString(1, nombre);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                ciudad = new Ciudad();
                ciudad.setId(rs.getInt("id"));
                ciudad.setNombre(rs.getString("nombre"));
            }
        } catch(SQLException e){
            e.printStackTrace();
        }
        // Devuelve null si no encontro
        return ciudad;
    }


    @Override
    public List<Ciudad> listar() {
        // Lista todas las ciudades existentes
        String sql = "SELECT * FROM ciudad";
        List<Ciudad> ciudades = new ArrayList<>();
        try (Statement st = getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                Ciudad c = new Ciudad();
                c.setId(rs.getInt("id"));
                c.setNombre(rs.getString("nombre"));
                ciudades.add(c);
            }
        } catch (SQLException e){
            e.printStackTrace();
        }
        // lista vacía si no hay registros
        return ciudades;
    }
}
