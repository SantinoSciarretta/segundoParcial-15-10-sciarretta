package edu.usal.excepciones;

public class DbConnectionException extends RuntimeException{
    public DbConnectionException(String mensaje) { super(mensaje); }
    public DbConnectionException(String mensaje, Throwable causa) { super(mensaje, causa); }
}
