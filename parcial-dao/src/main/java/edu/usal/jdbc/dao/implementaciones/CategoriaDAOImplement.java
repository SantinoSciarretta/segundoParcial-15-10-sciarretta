package edu.usal.jdbc.dao.implementaciones;

import edu.usal.jdbc.dao.interfaces.CategoriaDAOInterface;
import edu.usal.jdbc.dominio.Categoria;
import edu.usal.jdbc.util.MySQLConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CategoriaDAOImplement implements CategoriaDAOInterface {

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
    public Categoria buscarPorId(Integer id) {
        // Consulta pasando id como parametro
        String sql = "SELECT * FROM categoria WHERE id=?";
        Categoria categoria = null;
        try (PreparedStatement ps = getConnection().prepareStatement(sql)) {
            // Establecemos el parametro
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            // Si existe, guardamos el resultado en una instancia del objeto Categoria
            if (rs.next()) {
                categoria = new Categoria();
                categoria.setId(rs.getInt("id"));
                categoria.setCodigo(rs.getString("codigo"));
                categoria.setToneladasHasta(rs.getDouble("toneladas_hasta"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        // En caso de no encontrarlo devuelve null
        return categoria;
    }

    @Override
    public Categoria buscarPorCodigo(String codigo) {
        // Consulta pasando id como parametro
        String sql = "SELECT * FROM categoria WHERE codigo=?";
        Categoria categoria = null;
        try (PreparedStatement ps = getConnection().prepareStatement(sql)) {
            ps.setString(1, codigo);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                categoria = new Categoria();
                categoria.setId(rs.getInt("id"));
                categoria.setCodigo(rs.getString("codigo"));
                categoria.setToneladasHasta(rs.getDouble("toneladas_hasta"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        // En caso de no encontrarlo devuelve null
        return categoria;
    }

    @Override
    public List<Categoria> listar() {
        // Listado de todas las categorías
        String sql = "SELECT * FROM categoria";
        List<Categoria> categorias = new ArrayList<>();
        try (Statement st = getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            // Recorremos filas del resultado y lo guardamos en una lista
            while (rs.next()){
                Categoria c = new Categoria();
                c.setId(rs.getInt("id"));
                c.setCodigo(rs.getString("codigo"));
                c.setToneladasHasta(rs.getDouble("toneladas_hasta"));
                categorias.add(c);
            }
        } catch (SQLException e){
            e.printStackTrace();
        }
        // lista vacía si no hay registros
        return categorias;
    }
}
