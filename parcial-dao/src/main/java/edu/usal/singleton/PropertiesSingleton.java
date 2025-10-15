package edu.usal.singleton;

import edu.usal.excepciones.DbConnectionException;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class PropertiesSingleton {
    private static PropertiesSingleton instancia;
    private Properties prop;

    private PropertiesSingleton() {
        prop = new Properties();

        try (InputStream in = getClass().getClassLoader().getResourceAsStream("db.properties")) {
            if (in == null) throw new DbConnectionException("db.properties no encontrado");
            prop.load(in);
        } catch (IOException e) {
            throw new DbConnectionException("Error al leer db.properties", e);
        }
    }

    public static PropertiesSingleton getInstance() {
        if (instancia == null) {
            instancia = new PropertiesSingleton();
        }
        return instancia;
    }

    public String getProperty(String key){
        return prop.getProperty(key);
    }
}