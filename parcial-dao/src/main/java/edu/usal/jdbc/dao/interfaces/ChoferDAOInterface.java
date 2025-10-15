package edu.usal.jdbc.dao.interfaces;

import edu.usal.jdbc.dominio.Chofer;
import edu.usal.jdbc.dominio.Usuario;

import java.util.List;

public interface ChoferDAOInterface {

    // No retorna id porque requiere que el Usuario ya exista
    boolean insertar(Chofer chofer);
    boolean actualizar(Chofer chofer);
    boolean eliminar(Integer id);
    Chofer buscarPorIdUsuario(Integer id);
    Chofer buscarPorDni(String dni);
    List<Chofer> listar();
}
