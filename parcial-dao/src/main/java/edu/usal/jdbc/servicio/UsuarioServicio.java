package edu.usal.jdbc.servicio;

import edu.usal.excepciones.ServiceException;
import edu.usal.jdbc.dao.factory.UsuarioFactory;
import edu.usal.jdbc.dao.implementaciones.UsuarioDAOImplement;
import edu.usal.jdbc.dao.interfaces.UsuarioDAOInterface;
import edu.usal.jdbc.dominio.RolUsuario;
import edu.usal.jdbc.dominio.Usuario;
import edu.usal.jdbc.util.MySQLConnection;

import java.sql.Connection;
import java.sql.SQLException;

// Servicio encargado de la gestion de usuarios en el sistema

public class UsuarioServicio {

    // Realizamos la autenticacion del usuario en el sistema
    public Usuario login(String username, String password) throws SQLException {
        // Se obtiene el DAO correspondiente y se inyecta una conexión a la base
        UsuarioDAOInterface usuarioDAO = UsuarioFactory.getUsuarioDAO("database");
        Connection c = MySQLConnection.getConnection();
        c.setAutoCommit(false);
        ((UsuarioDAOImplement) usuarioDAO).setConnection(c);

        try {
            // Buscamos al usuario por su nombre de usuario
            Usuario u = usuarioDAO.buscarPorUsername(username);
            if (u == null) {
                throw new ServiceException("Usuario no encontrado.");
            }
            // Verificamos que la contraseña coincida con la almacenada
            if (!u.getPassword().equals(password)){
                throw new ServiceException("Contraseña incorrecta.");
            }
            // Si es correcto, confirmamos la transaccion
            c.commit();
            return u;
        } catch (SQLException | RuntimeException e) {
            c.rollback();
            throw e;
        } finally {
            c.close();
        }
    }

    // Buscamos usuario por nombre de usuario, solo permitido realizar por ADMIN
    public Usuario buscarPorUsername(Usuario admin, String username) throws SQLException {
        // Controlamos permisos
        if (!Permisos.requiereAdmin(admin)) {
            throw new ServiceException("Operación permitida solo para ADMIN.");
        }
        // DAO y conexión configurados
        UsuarioDAOInterface dao = UsuarioFactory.getUsuarioDAO("database");
        Connection c = MySQLConnection.getConnection();
        c.setAutoCommit(false);
        ((UsuarioDAOImplement) dao).setConnection(c);
        try {
            // Consultamos a base de datos
            Usuario u = dao.buscarPorUsername(username);
            c.commit();
            return u;
        } catch (SQLException | RuntimeException e) {
            c.rollback();
            throw e;
        } finally {
            c.close();
        }
    }

}
