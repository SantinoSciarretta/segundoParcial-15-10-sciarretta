package edu.usal.jdbc.dao.interfaces;

import edu.usal.jdbc.dominio.Recorrido;

import java.util.List;

public interface RecorridoDAOInterface {
    Recorrido buscarPorId(Integer id);
    Recorrido buscarPorCiudades(Integer idOrigen, Integer idDestino);
    List<Recorrido> listarPorOrigen(Integer idOrigen);
    List<Recorrido> listar();
}
