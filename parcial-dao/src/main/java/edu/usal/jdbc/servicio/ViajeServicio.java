package edu.usal.jdbc.servicio;

import edu.usal.excepciones.ServiceException;
import edu.usal.jdbc.dao.factory.*;
import edu.usal.jdbc.dao.implementaciones.*;
import edu.usal.jdbc.dao.interfaces.*;
import edu.usal.jdbc.dominio.*;
import edu.usal.jdbc.util.MySQLConnection;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.*;

// Servicio de negocio para gestionar viajes
public class ViajeServicio {

    // Devuelve los viajes del chofer logueado, requiere rol CHOFER
    public List<Viaje> verMisViajes(Usuario chofer) throws SQLException {
        if (!Permisos.requiereChofer(chofer)) {
            throw new ServiceException("Operación permitida solo para CHOFER.");
        }
        ViajeDAOInterface viajeDAO = ViajeFactory.getViajeDAO("database");
        Connection c = MySQLConnection.getConnection();
        c.setAutoCommit(false);
        ((ViajeDAOImplement) viajeDAO).setConnection(c);

        try {
            List<Viaje> lista = viajeDAO.buscarPorChofer(chofer.getId());
            c.commit();
            return lista;
        } catch (SQLException | RuntimeException e) { c.rollback(); throw e; }
        finally {
            c.close();
        }
    }


    // Crea viaje y lo deja en estado Pendiente
    public Integer crearViajePendiente(Usuario admin, String dniChofer, Integer idCamion, Integer idOrigen, Integer idDestino) throws SQLException {
        if (!Permisos.requiereAdmin(admin)) {
            throw new ServiceException("Operación permitida solo para ADMIN.");
        }

        // DAOs requeridos por el flujo
        ChoferDAOInterface choferDAO = ChoferFactory.getChoferDAO("database");
        CamionDAOInterface camionDAO = CamionFactory.getCamionDAO("database");
        CiudadDAOInterface ciudadDAO = CiudadFactory.getCiudadDAO("database");
        RecorridoDAOInterface recorridoDAO = RecorridoFactory.getRecorridoDAO("database");
        ViajeDAOInterface viajeDAO = ViajeFactory.getViajeDAO("database");
        CategoriaDAOInterface categoriaDAO = CategoriaFactory.getCategoriaDAO("database");

        // Conexión unica e inyectada a todos los DAOs (transaccion)
        Connection c = MySQLConnection.getConnection();
        c.setAutoCommit(false);
        ((ChoferDAOImplement) choferDAO).setConnection(c);
        ((CamionDAOImplement) camionDAO).setConnection(c);
        ((CiudadDAOImplement) ciudadDAO).setConnection(c);
        ((RecorridoDAOImplement) recorridoDAO).setConnection(c);
        ((ViajeDAOImplement) viajeDAO).setConnection(c);
        ((CategoriaDAOImplement) categoriaDAO).setConnection(c);

        try {
            // Buscamos chofer por DNI
            Chofer chofer = choferDAO.buscarPorDni(dniChofer);
            if (chofer == null){
                throw new ServiceException("Chofer no encontrado para DNI: " + dniChofer);
            }

            // Chequeamos que exista la categoria de Chofer
            if (chofer.getCategoria() == null || chofer.getCategoria().getId() == null) {
                throw new ServiceException("El chofer no tiene categoría asignada.");
            }
            Categoria categoria = categoriaDAO.buscarPorId(chofer.getCategoria().getId());
            if (categoria == null){
                throw new ServiceException("Categoría de chofer inexistente.");
            }

            // validamos camion elegido como “disponible para ese chofer”
            Camion camion = camionDAO.buscarPorId(idCamion);
            if (camion == null){
                throw new ServiceException("Camión inexistente.");
            }
            if (camion.getEstado() != EstadoCamion.DISPONIBLE) {
                throw new ServiceException("El camión no está disponible.");
            }
            // No puede haber viaje EN_CURSO con ese camion
            if (viajeDAO.existeEnCursoPorCamion(camion.getId())) {
                throw new ServiceException("El camión ya tiene un viaje en curso.");
            }
            // Chequeo si la categoria del Chofer le permite manejar camion con ciertas tns
            if (camion.getToneladasmax() > categoria.getToneladasHasta()) {
                throw new ServiceException("El camión excede la categoría del chofer.");
            }

            // Chequeamos y guardamos Origen y Destino
            Ciudad origen = ciudadDAO.buscarPorId(idOrigen);
            Ciudad destino = ciudadDAO.buscarPorId(idDestino);
            if (origen == null || destino == null) {
                throw new ServiceException("Origen/Destino inválidos.");
            }

            Recorrido recorrido = recorridoDAO.buscarPorCiudades(origen.getId(), destino.getId());
            if (recorrido == null)
                throw new ServiceException("No existe un recorrido configurado para ese origen/destino.");

            // validamos Chofer libre que no tenga otro viaje en curso
            if (viajeDAO.existeEnCursoPorChofer(chofer.getId()))
                throw new ServiceException("El chofer ya tiene un viaje en curso.");

            // realizamos calculos estimados
            int km = recorrido.getKm();
            int diasEstimados = (int) Math.ceil(km / 200.0);
            int tanquesEstimados = (int) Math.ceil((km * camion.getConsumoLitrosPorKm()) / camion.getTanqueLitros());

            // Creamos viajes PENDIENTES
            Viaje v = new Viaje();
            v.setChofer(chofer);
            v.setCamion(camion);
            v.setRecorrido(recorrido);
            v.setEstado(EstadoViaje.PENDIENTE);
            v.setFechaAsignacion(LocalDateTime.now());
            v.setDiasEstimados(diasEstimados);
            v.setTanquesEstimados(tanquesEstimados);
            v.setKmEstimados(km);

            Integer id = viajeDAO.insertar(v);
            if (id == null) throw new ServiceException("No se pudo crear el viaje.");

            c.commit();
            return id;
        } catch (SQLException | RuntimeException e) {
            c.rollback();
            throw e;
        } finally {
            c.close();
        }
    }

    // Cancela un viaje. Requiere ADMIN
    public boolean cancelar(Usuario admin, Integer idViaje) throws SQLException {
        if (!Permisos.requiereAdmin(admin)) {
            throw new ServiceException("Operación permitida solo para ADMIN.");
        }

        ViajeDAOInterface viajeDAO = ViajeFactory.getViajeDAO("database");
        Connection c = MySQLConnection.getConnection(); c.setAutoCommit(false);
        ((ViajeDAOImplement) viajeDAO).setConnection(c);

        try {
            boolean ok = viajeDAO.cancelar(idViaje); // DAO ya impide cancelar FINALIZADO
            if (!ok) throw new ServiceException("No fue posible cancelar el viaje.");
            c.commit(); return true;
        } catch (SQLException | RuntimeException e) { c.rollback(); throw e; }
        finally { c.close(); }
    }

    // Permite que el chofer marque como iniciado un viaje. pasa de PENDIENTE a EN CURSO
    // Requiere CHOFER
    public boolean iniciar(Usuario chofer, Integer idViaje) throws SQLException {
        if (!Permisos.requiereChofer(chofer)) {
            throw new ServiceException("Operación permitida solo para CHOFER.");
        }
        ViajeDAOInterface viajeDAO = ViajeFactory.getViajeDAO("database");
        Connection c = MySQLConnection.getConnection();
        c.setAutoCommit(false);
        ((ViajeDAOImplement) viajeDAO).setConnection(c);

        try {
            Viaje v = viajeDAO.buscarPorId(idViaje);
            if (v == null) throw new ServiceException("Viaje inexistente.");
            if (!v.getChofer().getId().equals(chofer.getId()))
                throw new ServiceException("El viaje no pertenece a este chofer.");

            // Evitar dos viajes en curso para el chofer o el camion
            if (viajeDAO.existeEnCursoPorChofer(chofer.getId()))
                throw new ServiceException("Ya tenés un viaje en curso.");
            if (viajeDAO.existeEnCursoPorCamion(v.getCamion().getId()))
                throw new ServiceException("El camión ya está en un viaje en curso.");

            boolean ok = viajeDAO.actualizarInicio(idViaje, LocalDateTime.now());
            if (!ok) throw new ServiceException("No se pudo iniciar (verificar estado PENDIENTE).");
            c.commit();
            return true;
        } catch (SQLException | RuntimeException e) {
            c.rollback();
            throw e;
        }
        finally {
            c.close();
        }
    }

    // Finaliza un viaje en CURSO, verifica que exista, que pertenezca al chofer que solicita
    // la accion y que el estado sea el correcto
    public boolean finalizar(Usuario chofer, Integer idViaje) throws SQLException {
        if (!Permisos.requiereChofer(chofer)) {
            throw new ServiceException("Operación permitida solo para CHOFER.");
        }

        ViajeDAOInterface viajeDAO = ViajeFactory.getViajeDAO("database");
        Connection c = MySQLConnection.getConnection(); c.setAutoCommit(false);
        ((ViajeDAOImplement) viajeDAO).setConnection(c);

        try {
            Viaje v = viajeDAO.buscarPorId(idViaje);
            if (v == null) throw new ServiceException("Viaje inexistente.");
            if (!v.getChofer().getId().equals(chofer.getId()))
                throw new ServiceException("El viaje no pertenece a este chofer.");
            boolean ok = viajeDAO.actualizarFin(idViaje, LocalDateTime.now());
            if (!ok) {
                throw new ServiceException("No se pudo finalizar (verificar estado EN_CURSO).");
            }
            c.commit();
            return true;
        } catch (SQLException | RuntimeException e) {
            c.rollback();
            throw e; }
        finally {
            c.close();
        }
    }

    // Lista Camiones disponibles y aptos para la categoria del chofer (PorDNI)

    public List<Camion> listarCamionesDisponiblesParaChoferDNI(Usuario admin, String dniChofer) throws SQLException {
        if (!Permisos.requiereAdmin(admin)) {
            throw new ServiceException("Operación permitida solo para ADMIN.");
        }

        ChoferDAOInterface choferDAO = ChoferFactory.getChoferDAO("database");
        CategoriaDAOInterface categoriaDAO = CategoriaFactory.getCategoriaDAO("database");
        CamionDAOInterface camionDAO = CamionFactory.getCamionDAO("database");
        ViajeDAOInterface viajeDAO = ViajeFactory.getViajeDAO("database");

        Connection c = MySQLConnection.getConnection();
        c.setAutoCommit(false);
        ((ChoferDAOImplement) choferDAO).setConnection(c);
        ((CategoriaDAOImplement) categoriaDAO).setConnection(c);
        ((CamionDAOImplement) camionDAO).setConnection(c);
        ((ViajeDAOImplement) viajeDAO).setConnection(c);

        try {
            //  Chofer + categoria
            Chofer chofer = choferDAO.buscarPorDni(dniChofer);
            if (chofer == null) throw new ServiceException("Chofer no encontrado para DNI: " + dniChofer);
            if (chofer.getCategoria() == null || chofer.getCategoria().getId() == null)
                throw new ServiceException("El chofer no tiene categoría asignada.");

            Categoria categoria = categoriaDAO.buscarPorId(chofer.getCategoria().getId());
            if (categoria == null) throw new ServiceException("Categoría de chofer inexistente.");

            // solo DISPONIBLES
            List<Camion> candidatos = camionDAO.buscarPorEstado(EstadoCamion.DISPONIBLE);

            // Filtro final, libres y dentro de la categoria del chofer
            List<Camion> aptos = new ArrayList<>();
            for (Camion ca : candidatos) {
                boolean camionLibre = !viajeDAO.existeEnCursoPorCamion(ca.getId());
                boolean dentroCategoria = ca.getToneladasmax() <= categoria.getToneladasHasta();
                if (camionLibre && dentroCategoria){
                    aptos.add(ca);
                }
            }
            c.commit();
            return aptos;
        } catch (SQLException | RuntimeException e) {
            c.rollback();
            throw e;
        } finally {
            c.close();
        }
    }

    // Igual que el anterior pero recibiendo el ID de usuario del chofer.
    // Requiere ADMIN.
    public List<Camion> listarCamionesDisponiblesParaChofer(Usuario admin, Integer idChofer) throws SQLException {
        if (!Permisos.requiereAdmin(admin)) {
            throw new ServiceException("Operación permitida solo para ADMIN.");
        }

        ChoferDAOInterface choferDAO = ChoferFactory.getChoferDAO("database");
        CategoriaDAOInterface categoriaDAO = CategoriaFactory.getCategoriaDAO("database");
        CamionDAOInterface camionDAO = CamionFactory.getCamionDAO("database");
        ViajeDAOInterface viajeDAO = ViajeFactory.getViajeDAO("database");

        Connection c = MySQLConnection.getConnection();
        c.setAutoCommit(false);
        ((ChoferDAOImplement) choferDAO).setConnection(c);
        ((CategoriaDAOImplement) categoriaDAO).setConnection(c);
        ((CamionDAOImplement) camionDAO).setConnection(c);
        ((ViajeDAOImplement) viajeDAO).setConnection(c);

        try {
            Chofer chofer = choferDAO.buscarPorIdUsuario(idChofer);
            if (chofer == null){
                throw new ServiceException("Chofer inexistente.");
            }
            if (chofer.getCategoria() == null || chofer.getCategoria().getId() == null){
                throw new ServiceException("El chofer no tiene categoría asignada.");
            }


            Categoria categoria = categoriaDAO.buscarPorId(chofer.getCategoria().getId());
            if (categoria == null){
                throw new ServiceException("Categoría de chofer inexistente.");
            }

            List<Camion> camionesDisponibles = camionDAO.buscarPorEstado(EstadoCamion.DISPONIBLE);

            List<Camion> aptos = new ArrayList<>();
            for (Camion ca : camionesDisponibles) {
                boolean camionLibre = !(viajeDAO.existeEnCursoPorCamion(ca.getId()));
                boolean dentroCategoria = ca.getToneladasmax() <= categoria.getToneladasHasta();
                if (camionLibre && dentroCategoria){
                    aptos.add(ca);
                }
            }

            c.commit();
            return aptos;

        } catch (SQLException | RuntimeException e) {
            c.rollback();
            throw e;
        } finally {
            c.close();
        }
    }

    // Lista todos los viajes del sistema. Requiere ADMIN.

    public List<Viaje> listarTodos(Usuario admin) throws SQLException {
        if (!Permisos.requiereAdmin(admin)) {
            throw new ServiceException("Operación permitida solo para ADMIN.");
        }

        ViajeDAOInterface viajeDAO = ViajeFactory.getViajeDAO("database");
        Connection c = MySQLConnection.getConnection(); c.setAutoCommit(false);
        ((ViajeDAOImplement) viajeDAO).setConnection(c);
        try {
            List<Viaje> lista = viajeDAO.listar();
            c.commit();
            return lista;
        } catch (SQLException | RuntimeException e) {
            c.rollback();
            throw e; }
        finally {
            c.close();
        }
    }

    //Busca un viaje por su ID. Requiere ADMIN.
    public Viaje buscarPorId(Usuario admin, Integer idViaje) throws SQLException {
        if (!Permisos.requiereAdmin(admin)) {
            throw new ServiceException("Operación permitida solo para ADMIN.");
        }

        ViajeDAOInterface viajeDAO = ViajeFactory.getViajeDAO("database");
        Connection c = MySQLConnection.getConnection(); c.setAutoCommit(false);
        ((ViajeDAOImplement) viajeDAO).setConnection(c);
        try {
            Viaje v = viajeDAO.buscarPorId(idViaje);
            c.commit();
            return v;
        } catch (SQLException | RuntimeException e) {
            c.rollback();
            throw e; }
        finally {
            c.close();
        }
    }

    // Devuelve el catálogo de ciudades. Utilizado en Combos
    public List<Ciudad> listarCiudades(Usuario admin) throws SQLException {
        if (!Permisos.requiereAdmin(admin)) {
            throw new ServiceException("Operación permitida solo para ADMIN.");
        }

        CiudadDAOInterface ciudadDAO = CiudadFactory.getCiudadDAO("database");
        Connection c = MySQLConnection.getConnection(); c.setAutoCommit(false);
        ((CiudadDAOImplement) ciudadDAO).setConnection(c);
        try {
            List<Ciudad> ciudades = ciudadDAO.listar();
            c.commit();
            return ciudades;
        } catch (SQLException | RuntimeException e) {
            c.rollback();
            throw e; }
        finally {
            c.close();
        }
    }

}
