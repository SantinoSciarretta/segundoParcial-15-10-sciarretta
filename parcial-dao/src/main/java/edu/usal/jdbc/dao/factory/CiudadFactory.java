package edu.usal.jdbc.dao.factory;

import edu.usal.jdbc.dao.implementaciones.CiudadDAOImplement;
import edu.usal.jdbc.dao.interfaces.CiudadDAOInterface;

public class CiudadFactory {

    // Crea la fuente de datos para CiudadDAO
    public static CiudadDAOInterface getCiudadDAO(String source) {
        if (source.equalsIgnoreCase("database")) {
            return new CiudadDAOImplement();
        } else {
            System.out.println("No se encontró la implementación");
            return null;
        }
    }
}

