package edu.usal.jdbc.dao.factory;

import edu.usal.jdbc.dao.implementaciones.UsuarioDAOImplement;
import edu.usal.jdbc.dao.interfaces.UsuarioDAOInterface;

public class UsuarioFactory {

    // Crea la fuente de datos para UsuarioDAO
    public static UsuarioDAOInterface getUsuarioDAO(String source) {
        if (source.equalsIgnoreCase("database")) {
            return new UsuarioDAOImplement();
        } else {
            System.out.println("No se encontró la implementación");
            return null;
        }
    }
}
