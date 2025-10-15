package edu.usal.jdbc.dao.interfaces;

import edu.usal.jdbc.dominio.Usuario;

import java.util.List;

public interface UsuarioDAOInterface {

    //Retorna id del nuevo Usuario
    Integer insertar(Usuario usuario);
    boolean actualizar(Usuario usuario);
    boolean eliminar(Integer id);
    Usuario buscarPorId(Integer id);
    Usuario buscarPorUsername(String username);
    List<Usuario> listar();
}
