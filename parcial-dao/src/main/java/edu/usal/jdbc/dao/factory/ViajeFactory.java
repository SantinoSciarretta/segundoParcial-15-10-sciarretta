package edu.usal.jdbc.dao.factory;

import edu.usal.jdbc.dao.implementaciones.ViajeDAOImplement;
import edu.usal.jdbc.dao.interfaces.ViajeDAOInterface;

public class ViajeFactory {

    // Crea la fuente de datos para ViajeDAO
    public static ViajeDAOInterface getViajeDAO(String source) {
        if (source.equalsIgnoreCase("database")) {
            return new ViajeDAOImplement();
        } else {
            System.out.println("No se encontró la implementación");
            return null;
        }
    }
}
