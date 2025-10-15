package edu.usal.jdbc.dao.implementaciones;

import edu.usal.jdbc.dao.interfaces.ChoferDAOInterface;
import edu.usal.jdbc.dominio.Categoria;
import edu.usal.jdbc.dominio.Chofer;
import edu.usal.jdbc.dominio.RolUsuario;
import edu.usal.jdbc.util.MySQLConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ChoferDAOImplement implements ChoferDAOInterface {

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
    public boolean insertar(Chofer chofer) {
        // Inserta el registro en tabla chofer. El id_usuario ya existe (viene de usuario)
        final String SQL = "INSERT INTO chofer (id_usuario, dni, nombre, apellido, telefono, categoria_id) " +
                "VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = getConnection().prepareStatement(SQL)) {
            // Cargo parámetros
            ps.setInt(1, chofer.getId());
            ps.setString(2, chofer.getDni());
            ps.setString(3, chofer.getNombre());
            ps.setString(4, chofer.getApellido());
            ps.setString(5, chofer.getTelefono());
            if (chofer.getCategoria() != null) {
                ps.setInt(6, chofer.getCategoria().getId());
            } else {
                ps.setNull(6, Types.INTEGER);
            }
            // Devuelve true si insertó una o mas filas
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    @Override
    public boolean actualizar(Chofer chofer) {
        // Actualiza datos del chofer usando id_usuario como clave
        final String SQL = "UPDATE chofer SET dni=?, nombre=?, apellido=?, telefono=?, categoria_id=? WHERE id_usuario=?";
        try (PreparedStatement ps = getConnection().prepareStatement(SQL)) {
            ps.setString(1, chofer.getDni());
            ps.setString(2, chofer.getNombre());
            ps.setString(3, chofer.getApellido());
            ps.setString(4, chofer.getTelefono());
            if (chofer.getCategoria() != null) {
                ps.setInt(5, chofer.getCategoria().getId());
            } else {
                ps.setNull(5, Types.INTEGER);
            }
            ps.setInt(6, chofer.getId());
            // Devuelve true si actualizo una o mas filas
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    @Override
    public boolean eliminar(Integer id) {
        // Borra chofer por id_usuario
        final String SQL = "DELETE FROM chofer WHERE id_usuario=?";
        try (PreparedStatement ps = getConnection().prepareStatement(SQL)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    @Override
    public Chofer buscarPorIdUsuario(Integer id) {
        // Trae datos combinados de usuario y chofer mediante INNER JOIN
        final String SQL = "SELECT u.id, u.username, u.pass, u.rol, c.id_usuario, c.dni, c.nombre, c.apellido, c.telefono, c.categoria_id " +
                "FROM usuario u INNER JOIN chofer c ON u.id = c.id_usuario WHERE u.id = ?";
        Chofer ch = null;
        try (PreparedStatement ps = getConnection().prepareStatement(SQL)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                // Si existe, mapeamos primero los campos de Usuario, luego los de Chofer
                if (rs.next()) {
                    ch = new Chofer();
                    // campos de Usuario (superclase)
                    ch.setId(rs.getInt("id"));
                    ch.setUsername(rs.getString("username"));
                    ch.setPassword(rs.getString("pass"));
                    ch.setRol(RolUsuario.valueOf(rs.getString("rol")));
                    // campos de Chofer
                    ch.setDni(rs.getString("dni"));
                    ch.setNombre(rs.getString("nombre"));
                    ch.setApellido(rs.getString("apellido"));
                    ch.setTelefono(rs.getString("telefono"));
                    // Cargamos categoría con solo el id
                    Categoria cat = new Categoria();
                    cat.setId(rs.getInt("categoria_id"));
                    ch.setCategoria(cat);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        // Devuelve null si no encontro
        return ch;
    }

    @Override
    public Chofer buscarPorDni(String dni) {
        // Traemos datos de chofer + usuario (heredados)
        final String SQL = "SELECT u.id, u.username, u.pass, u.rol, c.id_usuario, c.dni, c.nombre, c.apellido, c.telefono, c.categoria_id " +
                "FROM usuario u INNER JOIN chofer c ON u.id = c.id_usuario WHERE c.dni = ?";
        Chofer ch = null;
        try (PreparedStatement ps = getConnection().prepareStatement(SQL)) {
            ps.setString(1, dni);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    ch = new Chofer();
                    // campos de Usuario (superclase)
                    ch.setId(rs.getInt("id"));
                    ch.setUsername(rs.getString("username"));
                    ch.setPassword(rs.getString("pass"));
                    ch.setRol(RolUsuario.valueOf(rs.getString("rol")));
                    // campos de Chofer
                    ch.setDni(rs.getString("dni"));
                    ch.setNombre(rs.getString("nombre"));
                    ch.setApellido(rs.getString("apellido"));
                    ch.setTelefono(rs.getString("telefono"));
                    // Cargamos categoría con solo el id
                    Categoria cat = new Categoria();
                    cat.setId(rs.getInt("categoria_id"));
                    ch.setCategoria(cat);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        // Devuelve null si no encontro
        return ch;
    }

    @Override
    public List<Chofer> listar() {
        // Lista todos los choferes con datos de usuario
        final String SQL = "SELECT u.id, u.username, u.pass, u.rol, c.dni, c.nombre, c.apellido, c.telefono, c.categoria_id " +
                "FROM usuario u INNER JOIN chofer c ON u.id = c.id_usuario";
        List<Chofer> choferes = new ArrayList<>();
        try (Statement st = getConnection().createStatement();
             ResultSet rs = st.executeQuery(SQL)) {

            // Iteramos y mapeamos cada fila a un Chofer
            while (rs.next()) {
                Chofer ch = new Chofer();
                ch.setId(rs.getInt("id"));
                ch.setUsername(rs.getString("username"));
                ch.setPassword(rs.getString("pass"));
                ch.setRol(RolUsuario.valueOf(rs.getString("rol")));
                ch.setDni(rs.getString("dni"));
                ch.setNombre(rs.getString("nombre"));
                ch.setApellido(rs.getString("apellido"));
                ch.setTelefono(rs.getString("telefono"));
                Categoria cat = new Categoria();
                cat.setId(rs.getInt("categoria_id"));
                ch.setCategoria(cat);
                choferes.add(ch);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        // Devuelve Lista vacia si no hay registros
        return choferes;
    }
}
