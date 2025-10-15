package edu.usal.jdbc.dao.interfaces;

import edu.usal.jdbc.dominio.Categoria;

import java.util.List;

public interface CategoriaDAOInterface {
    Categoria buscarPorId(Integer id);
    Categoria buscarPorCodigo(String codigo);
    List<Categoria> listar();
}
