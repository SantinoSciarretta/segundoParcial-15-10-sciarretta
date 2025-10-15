package edu.usal.jdbc.servicio;

import edu.usal.excepciones.ServiceException;
import edu.usal.jdbc.dao.factory.ChoferFactory;
import edu.usal.jdbc.dao.factory.UsuarioFactory;
import edu.usal.jdbc.dao.implementaciones.ChoferDAOImplement;
import edu.usal.jdbc.dao.implementaciones.UsuarioDAOImplement;
import edu.usal.jdbc.dao.interfaces.ChoferDAOInterface;
import edu.usal.jdbc.dao.interfaces.UsuarioDAOInterface;
import edu.usal.jdbc.dominio.Chofer;
import edu.usal.jdbc.dominio.RolUsuario;
import edu.usal.jdbc.dominio.Usuario;
import edu.usal.jdbc.util.MySQLConnection;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public class ChoferServicio {

    // Realiza la el alta de un Usuario primero y luego el alta de un Chofer con el idUsuario
    // Como PK compartida. Requiere que el Usuario que realiza esta accion sea ADMIN
    public Integer altaChofer(Usuario admin, Chofer chofer) throws SQLException {

        if (!Permisos.requiereAdmin(admin)) {
            throw new ServiceException("Operación permitida solo para ADMIN.");
        }
        // Chequeamos que los datos del Chofer no esten vacios y sean validos
        if (chofer == null){
            throw new ServiceException("Datos de chofer inválidos.");
        }
        if (chofer.getDni() == null) {
            throw new ServiceException("El DNI es obligatorio.");
        }
        // Se instancian los DAOS y se le setea una coneccion unica por transaccion
        UsuarioDAOInterface usuarioDAO = UsuarioFactory.getUsuarioDAO("database");
        ChoferDAOInterface choferDAO = ChoferFactory.getChoferDAO("database");
        Connection c = MySQLConnection.getConnection();
        // Comienza la transaccion
        c.setAutoCommit(false);
        ((UsuarioDAOImplement) usuarioDAO).setConnection(c);
        ((ChoferDAOImplement) choferDAO).setConnection(c);

        try {
            // Creamos usuario con rol CHOFER
            Usuario u = new Usuario();
            u.setUsername(chofer.getUsername());
            u.setPassword(chofer.getPassword());
            u.setRol(RolUsuario.CHOFER);

            Integer idUsuario = usuarioDAO.insertar(u);
            if (idUsuario == null){
                throw new ServiceException("No se pudo crear el usuario del chofer.");
            }

            // Insertamos chofer con el mismo id (PK compartida)
            chofer.setId(idUsuario);
            boolean insertarChofer = choferDAO.insertar(chofer);
            if (!insertarChofer) {
                throw new ServiceException("No se pudo crear el chofer.");
            }
            // Si se inserta con exito se realiza el commit
            c.commit();
            return idUsuario;
        } catch (SQLException | RuntimeException e) {
            // Si hay un error revertimos
            c.rollback();
            throw e;
        } finally {
            // Cerramos la conexion
            c.close();
        }
    }

    // Se actualiza los datos de choer pero no actualiza username, password o rol
    // Puede ejecutarlo unicamente un usuario ADMIN
    public boolean actualizarChofer(Usuario admin, Chofer chofer) throws SQLException {

        if (!Permisos.requiereAdmin(admin)) {
            throw new ServiceException("Operación permitida solo para ADMIN.");
        }

        // Se instancian los DAOS y se le setea una coneccion unica por transaccion
        ChoferDAOInterface choferDAO = ChoferFactory.getChoferDAO("database");
        Connection c = MySQLConnection.getConnection();
        c.setAutoCommit(false);
        ((ChoferDAOImplement) choferDAO).setConnection(c);

        try {
            boolean actualizarCh= choferDAO.actualizar(chofer);
            if (!actualizarCh) {
                throw new ServiceException("No se pudo actualizar el chofer.");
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

    // Se elimina un Chofer por su ID. Se requiere ser admin para poder realizarlo
    // Elimina registro de chofer y luego de Usuario (Tabla Padre)
    public boolean eliminarChofer(Usuario admin, Integer idUsuarioChofer) throws SQLException {

        if (!Permisos.requiereAdmin(admin)) {
            throw new ServiceException("Operación permitida solo para ADMIN.");
        }

        // Se instancian los DAOS y se le setea una coneccion unica por transaccion
        UsuarioDAOInterface usuarioDAO = UsuarioFactory.getUsuarioDAO("database");
        ChoferDAOInterface choferDAO = ChoferFactory.getChoferDAO("database");
        Connection c = MySQLConnection.getConnection();
        c.setAutoCommit(false);
        ((UsuarioDAOImplement) usuarioDAO).setConnection(c);
        ((ChoferDAOImplement) choferDAO).setConnection(c);

        try {
            // Borra primero Chofer
            boolean borrarChofer = choferDAO.eliminar(idUsuarioChofer);
            if (!borrarChofer) {
                throw new ServiceException("No se pudo eliminar el chofer.");
            }
            // Si borrarChofer fue exitoso borra Usuario asociado a chofer
            boolean borrarUsuario = usuarioDAO.eliminar(idUsuarioChofer);
            if (!borrarUsuario){
                throw new ServiceException("No se pudo eliminar el usuario.");
            }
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

    // Devuelve el perfil del chofer logueado. Requiere que el Usuario sea Tipo Chofer
    public Chofer verMiPerfil(Usuario choferLogueado) throws SQLException {

        if (!Permisos.requiereChofer(choferLogueado)) {
            throw new ServiceException("Operación permitida solo para CHOFER.");
        }

        ChoferDAOInterface choferDAO = ChoferFactory.getChoferDAO("database");
        Connection c = MySQLConnection.getConnection(); c.setAutoCommit(false);
        ((ChoferDAOImplement) choferDAO).setConnection(c);

        try {
            Chofer ch = choferDAO.buscarPorIdUsuario(choferLogueado.getId());
            c.commit();
            return ch;
        } catch (SQLException | RuntimeException e) { c.rollback(); throw e; }
        finally {
            c.close();
        }
    }

    // Busca Chofer Por su ID de Usuario. Requiere admin
    public Chofer buscarPorIdUsuario(Usuario admin, Integer idUsuario) throws SQLException {

        if (!Permisos.requiereAdmin(admin)) {
            throw new ServiceException("Operación permitida solo para ADMIN.");
        }
        ChoferDAOInterface choferDAO = ChoferFactory.getChoferDAO("database");
        Connection c = MySQLConnection.getConnection(); c.setAutoCommit(false);
        ((ChoferDAOImplement) choferDAO).setConnection(c);
        try {
            Chofer ch = choferDAO.buscarPorIdUsuario(idUsuario);
            c.commit();
            return ch;
        } catch (SQLException | RuntimeException e) {
            c.rollback(); throw e;
        } finally {
            c.close();
        }
    }

    // Lista todos los choferes. Requiere ADMIN
    public List<Chofer> listar(Usuario admin) throws SQLException {

        if (!Permisos.requiereAdmin(admin)) {
            throw new ServiceException("Operación permitida solo para ADMIN.");
        }
        ChoferDAOInterface choferDAO = ChoferFactory.getChoferDAO("database");
        Connection c = MySQLConnection.getConnection(); c.setAutoCommit(false);
        ((ChoferDAOImplement) choferDAO).setConnection(c);

        try {
            var l = choferDAO.listar();
            c.commit();
            return l;
        }
        catch (SQLException | RuntimeException e) {
            c.rollback();
            throw e;
        }
        finally {
            c.close();
        }
    }
}

