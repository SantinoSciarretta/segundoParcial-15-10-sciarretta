package edu.usal.jdbc.servicio;

import edu.usal.jdbc.dao.factory.RecorridoFactory;
import edu.usal.jdbc.dao.implementaciones.RecorridoDAOImplement;
import edu.usal.jdbc.dao.interfaces.RecorridoDAOInterface;
import edu.usal.jdbc.dominio.Recorrido;
import edu.usal.jdbc.dominio.Usuario;
import edu.usal.jdbc.util.MySQLConnection;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public class RecorridoServicio {

    // Listar todos los recorridos
    public List<Recorrido> listar() throws SQLException {
        RecorridoDAOInterface dao = RecorridoFactory.getRecorridoDAO("database");
        Connection c = MySQLConnection.getConnection(); c.setAutoCommit(false);
        ((RecorridoDAOImplement) dao).setConnection(c);

        try {
            List<Recorrido> l = dao.listar();
            c.commit();
            return l;
        } catch (SQLException | RuntimeException e) {
            c.rollback();
            throw e;
        } finally {
            c.close();
        }
    }

    // Listar recorridos por Origen
    public List<Recorrido> listarPorOrigen(Integer idOrigen) throws SQLException {
        RecorridoDAOInterface dao = RecorridoFactory.getRecorridoDAO("database");
        Connection c = MySQLConnection.getConnection(); c.setAutoCommit(false);
        ((RecorridoDAOImplement) dao).setConnection(c);

        try {
            List<Recorrido> l = dao.listarPorOrigen(idOrigen);
            c.commit();
            return l;
        } catch (SQLException | RuntimeException e) {
            c.rollback();
            throw e;
        } finally {
            c.close();
        }
    }

    // Buscaar recorridos por ciudad origen y ciudad destino
    public Recorrido buscarPorCiudades(Integer idOrigen, Integer idDestino) throws SQLException {
        RecorridoDAOInterface dao = RecorridoFactory.getRecorridoDAO("database");
        Connection c = MySQLConnection.getConnection(); c.setAutoCommit(false);
        ((RecorridoDAOImplement) dao).setConnection(c);

        try {
            Recorrido r = dao.buscarPorCiudades(idOrigen, idDestino);
            c.commit(); return r;
        } catch (SQLException | RuntimeException e) {
            c.rollback(); throw e;
        } finally { c.close(); }
    }
}

