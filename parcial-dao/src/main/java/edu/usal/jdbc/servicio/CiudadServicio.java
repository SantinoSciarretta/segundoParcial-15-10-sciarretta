package edu.usal.jdbc.servicio;

import edu.usal.jdbc.dao.factory.CiudadFactory;
import edu.usal.jdbc.dao.implementaciones.CiudadDAOImplement;
import edu.usal.jdbc.dao.interfaces.CiudadDAOInterface;
import edu.usal.jdbc.dominio.Ciudad;
import edu.usal.jdbc.dominio.Usuario;
import edu.usal.jdbc.util.MySQLConnection;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public class CiudadServicio {

    // Devuelve la lista completa de las ciudades
    public List<Ciudad> listar() throws SQLException {
        // Se obtiene la implementacion del DAO y se inyecta la conexion compartida
        CiudadDAOInterface dao = CiudadFactory.getCiudadDAO("database");
        Connection c = MySQLConnection.getConnection(); c.setAutoCommit(false);
        ((CiudadDAOImplement) dao).setConnection(c);

        try {
            // Se consulta la lista completa de ciudades
            List<Ciudad> l = dao.listar();
            c.commit(); return l;
        } catch (SQLException | RuntimeException e) {
            // Rollback ante cualquier error de base de datos o ejecución
            c.rollback();
            throw e;
        } finally {
            c.close();
        }
    }

    // Busca una ciudad por su nombre exacto.
    public Ciudad buscarPorNombre(String nombre) throws SQLException {
        CiudadDAOInterface dao = CiudadFactory.getCiudadDAO("database");
        Connection c = MySQLConnection.getConnection(); c.setAutoCommit(false);
        ((CiudadDAOImplement) dao).setConnection(c);

        try {
            Ciudad ciu = dao.buscarPorNombre(nombre);
            c.commit();
            return ciu;
        } catch (SQLException | RuntimeException e) {
            c.rollback();
            throw e;
        } finally {
            c.close();
        }
    }
}
