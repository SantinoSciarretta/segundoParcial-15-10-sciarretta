package edu.usal.jdbc.dao.interfaces;

import edu.usal.jdbc.dominio.Camion;
import edu.usal.jdbc.dominio.EstadoCamion;

import java.util.List;

public interface CamionDAOInterface {

    Integer insertar(Camion camion);
    boolean actualizar(Camion camion);
    boolean eliminar(Camion camion);

    Camion buscarPorId (Integer id);
    Camion buscarPorDominio(String dominio);
    List<Camion> buscarPorEstado(EstadoCamion estado);
    List<Camion> listar();

}
