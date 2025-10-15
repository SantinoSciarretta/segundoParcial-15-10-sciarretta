package edu.usal.jdbc.test;

import edu.usal.jdbc.util.MySQLConnection;

import java.sql.Connection;
import java.sql.SQLException;

public class TestConexion {

    public static void main(String[] args) {
        System.out.println("Probando conexión con la base de datos...");

        try (Connection con = MySQLConnection.getConnection()) {
            if (con != null && !con.isClosed()) {
                System.out.println("✅ Conexión exitosa a la base de datos!");
            } else {
                System.out.println("❌ No se pudo establecer la conexión.");
            }
        } catch (SQLException e) {
            System.out.println("❌ Error al conectar con la base de datos:");
            e.printStackTrace();
        }
    }
}