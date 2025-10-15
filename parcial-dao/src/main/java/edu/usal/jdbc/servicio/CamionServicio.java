package edu.usal.jdbc.servicio;

import edu.usal.excepciones.ServiceException;
import edu.usal.jdbc.dao.factory.CamionFactory;
import edu.usal.jdbc.dao.implementaciones.CamionDAOImplement;
import edu.usal.jdbc.dao.interfaces.CamionDAOInterface;
import edu.usal.jdbc.dominio.Camion;
import edu.usal.jdbc.dominio.EstadoCamion;
import edu.usal.jdbc.dominio.Usuario;
import edu.usal.jdbc.util.MySQLConnection;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

// Servicio para Gestionar Camiones

public class CamionServicio {

    private CamionDAOInterface camionDAO;

    // Da de alta un camion. Requiere que el usuario que lo realiza sea de tipo ADMIN
    public Integer altaCamion(Usuario admin, Camion camion) throws SQLException {
        // Chequea permisos dependiendo el tipo usuario
        if (!Permisos.requiereAdmin(admin)) {
            throw new ServiceException("Operación permitida solo para ADMIN.");
        }

        // Valida los datos para luego realizar la insercion
        if (camion == null) {
            throw new ServiceException("Datos de camión inválidos.");
        }
        if (camion.getDominio() == null) {
            throw new ServiceException("El dominio es obligatorio.");
        }
        if (camion.getToneladasmax() <= 0 || camion.getTanqueLitros() <= 0 || camion.getConsumoLitrosPorKm() <= 0){
            throw new ServiceException("Parámetros de capacidad/consumo inválidos.");
        }

        // Instanciamos el DAO y preparamos la conexion
        CamionDAOInterface camionDAO = CamionFactory.getCamionDAO("database");
        Connection connection = MySQLConnection.getConnection();
        // Iniciamos Transaccion
        connection.setAutoCommit(false);
        // Inyectamos la misma conexion en el DAO
        ((CamionDAOImplement) camionDAO).setConnection(connection);

        try {
            // Chequeo de dominio único
            if (camionDAO.buscarPorDominio(camion.getDominio()) != null) {
                throw new ServiceException("El dominio ya existe.");
            }
            // Realiza el insert y chequea que el id sea valido
            Integer id = camionDAO.insertar(camion);
            if (id == null || id <= 0){
                throw new ServiceException("No se pudo guardar el camión.");
            }
            // Si el id es valido se realiza la transaccion
            connection.commit();
            return id;
        } catch (SQLException | RuntimeException e) {
            // Rollback por si hubo fallos en SQL o Runtime
            connection.rollback();
            throw e;
        } finally {
            // Cierra la Conexion
            connection.close();
        }
    }

    // Se modifican los datos de un camion. El usuario solicitante debe ser admin
    public boolean modificarCamion(Usuario admin, Camion camion) throws SQLException {
        if (!Permisos.requiereAdmin(admin)) {
            throw new ServiceException("Operación permitida solo para ADMIN.");
        }
        // Instanciamos el DAO y preparamos la conexion
        CamionDAOInterface dao = CamionFactory.getCamionDAO("database");
        Connection c = MySQLConnection.getConnection();
        //Iniciamos Transaccion
        c.setAutoCommit(false);
        // Inyectamos la misma conexion en el DAO
        ((CamionDAOImplement) dao).setConnection(c);

        try {
            // Verifico que el camion exista antes de actualizar
            Camion camionBuscado = dao.buscarPorId(camion.getId());
            if (camionBuscado == null) throw new ServiceException("Camión inexistente.");

            // Realizo actualizacion y chequeo si devuelve true
            boolean modificacion = dao.actualizar(camion);
            if (!modificacion) {
                throw new ServiceException("No se pudo actualizar el camión.");
            }
            c.commit();
            return true;
        } catch (SQLException | RuntimeException e) {
            c.rollback();
            throw e;
        } finally {
            c.close();
        }
    }

    // Elimina un Camion por ID, tambien requierer que el usuario sea ADMIN
    public boolean eliminarCamion(Usuario admin, Integer idCamion) throws SQLException {
        if (!Permisos.requiereAdmin(admin)) {
            throw new ServiceException("Operación permitida solo para ADMIN.");
        }

        // Instanciamos el DAO y preparamos la conexion
        CamionDAOInterface dao = CamionFactory.getCamionDAO("database");
        Connection c = MySQLConnection.getConnection();
        c.setAutoCommit(false);
        // Inyectamos la misma conexion en el DAO
        ((CamionDAOImplement) dao).setConnection(c);

        try {
            // Verifico existencia antes de eliminar
            Camion cam = dao.buscarPorId(idCamion);
            if (cam == null) {
                throw new ServiceException("Camión inexistente.");
            }
            boolean eliminar = dao.eliminar(cam);
            if (!eliminar) {
                throw new ServiceException("No se pudo eliminar el camión.");
            }
            c.commit();
            return true;
        } catch (SQLException | RuntimeException e) {
            c.rollback();
            throw e;
        } finally {
            // Cierro Conexion
            c.close();
        }
    }

    // Lista todos los camiones (sin restricción de rol).
    public List<Camion> listar(Usuario usuario) throws SQLException {
        // cualquier rol
        CamionDAOInterface dao = CamionFactory.getCamionDAO("database");
        Connection c = MySQLConnection.getConnection(); c.setAutoCommit(false);
        ((CamionDAOImplement) dao).setConnection(c);
        try {
            List<Camion> camiones = dao.listar();
            c.commit();
            return camiones;
        } catch (SQLException | RuntimeException e) {
            c.rollback();
            throw e;
        } finally {
            c.close();
        }
    }

    //Busca un camion por ID. Requiere que el Usuario solicitante sea ADMIN

    public Camion buscarPorId(Usuario usuario, Integer idCamion) throws SQLException {
        if (!Permisos.requiereAdmin(usuario)) {
            throw new ServiceException("Operación permitida solo para ADMIN.");
        }

        CamionDAOInterface dao = CamionFactory.getCamionDAO("database");
        Connection c = MySQLConnection.getConnection();
        c.setAutoCommit(false);
        ((CamionDAOImplement) dao).setConnection(c);
        try {
            Camion cam = dao.buscarPorId(idCamion);
            c.commit();
            return cam;
        } catch (SQLException | RuntimeException e) {
            c.rollback();
            throw e;
        } finally {
            c.close();
        }
    }
}

