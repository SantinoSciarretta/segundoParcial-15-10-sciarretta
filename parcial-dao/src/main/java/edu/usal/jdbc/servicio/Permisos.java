package edu.usal.jdbc.servicio;

import edu.usal.jdbc.dominio.RolUsuario;
import edu.usal.jdbc.dominio.Usuario;

// Clase utilitaria para control de permisos por rol de Usuario

public class Permisos {
    //Verifica si el usuario tiene rol ADMIN.
    public static boolean requiereAdmin(Usuario ejecutor) {
        if (ejecutor == null || ejecutor.getRol() != RolUsuario.ADMIN) {
            return false;
        } else {
            return true;
        }
    }
    //Verifica si el usuario tiene rol CHOFER.
    public static boolean requiereChofer(Usuario ejecutor) {
        if (ejecutor == null || ejecutor.getRol() != RolUsuario.CHOFER) {
            return false;
        } else {
            return true;
        }
    }
}
