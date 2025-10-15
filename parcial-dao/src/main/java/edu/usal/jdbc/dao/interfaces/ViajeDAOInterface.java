package edu.usal.jdbc.dao.interfaces;
import edu.usal.jdbc.dominio.EstadoViaje;
import edu.usal.jdbc.dominio.Viaje;

import java.time.LocalDateTime;
import java.util.List;

public interface ViajeDAOInterface {

    // ABM
    Integer insertar(Viaje viaje);
    boolean actualizar(Viaje viaje);
    boolean eliminar(Integer id);

    // Para buscar datos necesarios
    Viaje buscarPorId(Integer id);
    List<Viaje> buscarPorChofer(Integer idChofer);
    List<Viaje> buscarPorEstado(EstadoViaje estado);
    Viaje buscarEnCursoPorChofer(Integer idChofer);
    Viaje buscarEnCursoPorCamion(Integer idCamion);

    // Marca el inicio o finalizacion del viaje cambiando el estado del viaje
    boolean actualizarInicio(Integer id, LocalDateTime inicio);
    boolean actualizarFin(Integer id, LocalDateTime fin);

    boolean cancelar(Integer id);

    // Chequear si un camion tiene viaje en Curso
    boolean existeEnCursoPorChofer(Integer idChofer);
    boolean existeEnCursoPorCamion(Integer idCamion);

    List<Viaje> listar();
}
