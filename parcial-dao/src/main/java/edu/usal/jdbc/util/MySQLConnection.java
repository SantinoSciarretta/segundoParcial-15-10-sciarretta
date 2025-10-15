package edu.usal.jdbc.util;
import edu.usal.singleton.PropertiesSingleton;

import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class MySQLConnection {

    private static final String URL;
    private static final String User;
    private static final String Password;
    private static final String Driver;

    static {
        // Se lee una sola vez desde el singleton
        PropertiesSingleton p = PropertiesSingleton.getInstance();
        URL = p.getProperty("db.url");
        User = p.getProperty("db.user");
        Password = p.getProperty("db.password");
        Driver = p.getProperty("db.driver");

        // Se registra el driver una sola vez
        try {
            Class.forName(Driver);
        } catch (ClassNotFoundException e) {
            throw new RuntimeException("Driver JDBC no encontrado: " + Driver, e);
        }
    }

    private MySQLConnection(){}

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, User, Password);
    }
}