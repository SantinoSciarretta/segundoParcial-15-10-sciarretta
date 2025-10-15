package edu.usal.jdbc.dao.factory;

import edu.usal.jdbc.dao.implementaciones.CamionDAOImplement;
import edu.usal.jdbc.dao.interfaces.CamionDAOInterface;

public class CamionFactory {

    // Crea la fuente de datos para CamionDAO
    public static CamionDAOInterface getCamionDAO(String source) {
        if (source.equalsIgnoreCase("database")) {
            return new CamionDAOImplement();
        } else {
            System.out.println("No se encontró la implementación");
            return null;
        }
    }
}
