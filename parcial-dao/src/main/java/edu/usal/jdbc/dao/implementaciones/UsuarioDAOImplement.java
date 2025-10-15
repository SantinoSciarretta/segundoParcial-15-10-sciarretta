package edu.usal.jdbc.dao.implementaciones;

import edu.usal.jdbc.dao.interfaces.UsuarioDAOInterface;
import edu.usal.jdbc.dominio.RolUsuario;
import edu.usal.jdbc.dominio.Usuario;
import edu.usal.jdbc.util.MySQLConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UsuarioDAOImplement implements UsuarioDAOInterface {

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
    public Integer insertar(Usuario usuario) {
        // Inserta usuario y devuelve el id generado (o null si falla)
        final String SQL = "INSERT INTO usuario (username, pass, rol) VALUES (?, ?, ?)";
        Integer idUsuario = null;
        try (PreparedStatement ps = getConnection().prepareStatement(SQL, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, usuario.getUsername());
            ps.setString(2, usuario.getPassword());     // columna: pass
            ps.setString(3, usuario.getRol().name());   // enum('ADMIN','CHOFER')
            ps.executeUpdate();
            // Recuperamos clave generada
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()){
                    idUsuario = rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return idUsuario;
    }

    @Override
    public boolean actualizar(Usuario usuario) {
        // Actualiza datos del usuario por id
        final String SQL = "UPDATE usuario SET username=?, pass=?, rol=? WHERE id=?";
        try (PreparedStatement ps = getConnection().prepareStatement(SQL)) {
            ps.setString(1, usuario.getUsername());
            ps.setString(2, usuario.getPassword());
            ps.setString(3, usuario.getRol().name());
            ps.setInt(4, usuario.getId());
            // Devuelve True si una o mas filas fueron afectadas
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    @Override
    public boolean eliminar(Integer id) {
        // Elimina usuario por id
        final String SQL = "DELETE FROM usuario WHERE id=?";
        try (PreparedStatement ps = getConnection().prepareStatement(SQL)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    @Override
    public Usuario buscarPorId(Integer id) {
        // Busca un usuario por id (devuelve null si no existe)
        final String SQL = "SELECT id, username, pass, rol FROM usuario WHERE id=?";
        Usuario u = null;
        try (PreparedStatement ps = getConnection().prepareStatement(SQL)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    u = new Usuario();
                    u.setId(rs.getInt("id"));
                    u.setUsername(rs.getString("username"));
                    u.setPassword(rs.getString("pass"));
                    u.setRol(RolUsuario.valueOf(rs.getString("rol")));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return u;
    }

    @Override
    public Usuario buscarPorUsername(String username) {
        // Busca un usuario por username exacto
        final String SQL = "SELECT id, username, pass, rol FROM usuario WHERE username=?";
        Usuario u = null;
        try (PreparedStatement ps = getConnection().prepareStatement(SQL)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    u = new Usuario();
                    u.setId(rs.getInt("id"));
                    u.setUsername(rs.getString("username"));
                    u.setPassword(rs.getString("pass"));
                    u.setRol(RolUsuario.valueOf(rs.getString("rol")));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return u;
    }

    @Override
    public List<Usuario> listar() {
        // Lista todos los usuarios
        final String SQL = "SELECT id, username, pass, rol FROM usuario";
        List<Usuario> lista = new ArrayList<>();
        try (Statement st = getConnection().createStatement();
             ResultSet rs = st.executeQuery(SQL)) {
            while (rs.next()) {
                Usuario u = new Usuario();
                u.setId(rs.getInt("id"));
                u.setUsername(rs.getString("username"));
                u.setPassword(rs.getString("pass"));
                u.setRol(RolUsuario.valueOf(rs.getString("rol")));
                lista.add(u);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista;
    }
}
