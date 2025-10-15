package edu.usal.jdbc.dao.factory;

import edu.usal.jdbc.dao.implementaciones.CategoriaDAOImplement;
import edu.usal.jdbc.dao.interfaces.CategoriaDAOInterface;

public class CategoriaFactory {

    // Crea la fuente de datos para CategoriaDAO
    public static CategoriaDAOInterface getCategoriaDAO(String source) {
        if (source.equalsIgnoreCase("database")) {
            return new CategoriaDAOImplement();
        } else {
            System.out.println("No se encontró la implementación");
            return null;
        }
    }
}
