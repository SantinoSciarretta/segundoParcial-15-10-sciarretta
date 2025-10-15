package edu.usal.jdbc.dao.factory;

import edu.usal.jdbc.dao.implementaciones.RecorridoDAOImplement;
import edu.usal.jdbc.dao.interfaces.RecorridoDAOInterface;

public class RecorridoFactory {

    // Crea la fuente de datos para RecorridoDAO
    public static RecorridoDAOInterface getRecorridoDAO(String source) {
        if (source.equalsIgnoreCase("database")) {
            return new RecorridoDAOImplement();
        } else {
            System.out.println("No se encontró la implementación");
            return null;
        }
    }
}
