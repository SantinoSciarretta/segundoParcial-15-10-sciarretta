package edu.usal.jdbc.servicio;

import edu.usal.jdbc.dao.factory.CategoriaFactory;
import edu.usal.jdbc.dao.implementaciones.CategoriaDAOImplement;
import edu.usal.jdbc.dao.interfaces.CategoriaDAOInterface;
import edu.usal.jdbc.dominio.Categoria;
import edu.usal.jdbc.dominio.Usuario;
import edu.usal.jdbc.util.MySQLConnection;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public class CategoriaServicio {

    // Lista todas las categorias
    public List<Categoria> listar() throws SQLException {

        CategoriaDAOInterface dao = CategoriaFactory.getCategoriaDAO("database");
        Connection c = MySQLConnection.getConnection(); c.setAutoCommit(false);
        ((CategoriaDAOImplement) dao).setConnection(c);

        try {
            List<Categoria> l = dao.listar();
            c.commit(); return l;
        } catch (SQLException | RuntimeException e) {
            c.rollback();
            throw e;
        } finally {
            c.close();
        }
    }
}
