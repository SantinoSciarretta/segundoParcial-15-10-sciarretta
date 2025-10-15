package edu.usal.jdbc.dao.interfaces;

import edu.usal.jdbc.dominio.Ciudad;

import java.util.List;

public interface CiudadDAOInterface {
    Ciudad buscarPorId(Integer id);
    Ciudad buscarPorNombre(String nombre);
    List<Ciudad> listar();
}
