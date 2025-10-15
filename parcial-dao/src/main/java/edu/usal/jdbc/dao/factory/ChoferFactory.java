package edu.usal.jdbc.dao.factory;

import edu.usal.jdbc.dao.implementaciones.ChoferDAOImplement;
import edu.usal.jdbc.dao.interfaces.ChoferDAOInterface;

public class ChoferFactory {

    // Crea la fuente de datos para ChoferDAO
    public static ChoferDAOInterface getChoferDAO(String source) {
        if (source.equalsIgnoreCase("database")) {
            return new ChoferDAOImplement();
        } else {
            System.out.println("No se encontró la implementación");
            return null;
        }
    }
}
