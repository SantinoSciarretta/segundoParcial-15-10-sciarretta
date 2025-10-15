package edu.usal.jdbc.dao.implementaciones;

import edu.usal.jdbc.dao.interfaces.CamionDAOInterface;
import edu.usal.jdbc.dominio.Camion;
import edu.usal.jdbc.dominio.EstadoCamion;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CamionDAOImplement implements CamionDAOInterface {

    // Conexión inyectada desde la capa Servicio (una por transacción)
    private Connection conn;

    // Permite inyectar la conexión que controlará el Servicio
    public void setConnection(Connection conn) {
        this.conn = conn;
    }

    // Espera que la capa de servicio realice el setConnection. Devuelve la conexion inyectada, sino SQLException
    public Connection getConnection() throws SQLException {
        if (this.conn == null) {
            throw new SQLException("Connection no inyectada");
        } else {
           return this.conn;
        }
    }

    // Alta de Camion
    @Override
    public Integer insertar(Camion camion) {
        String sql = "INSERT INTO camion (dominio, marca, modelo, toneladas_max, tanque_litros, consumo_litros_x_km, estado) VALUES (?, ?, ?, ?, ?, ?, ?)";
        Integer idCamion = null;
        // Devuelve Id generado con la insercion en la base de datos
        try (PreparedStatement ps = getConnection().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)){
                // Inserta en la query los datos para cada uno de los ? indicando de cual se trata
                ps.setString(1, camion.getDominio());
                ps.setString(2, camion.getMarca());
                ps.setString(3, camion.getModelo());
                ps.setDouble(4, camion.getToneladasmax());
                ps.setDouble(5, camion.getTanqueLitros());
                ps.setDouble(6, camion.getConsumoLitrosPorKm());
                ps.setString(7, camion.getEstado().name());

                ps.executeUpdate();
                ResultSet rs = ps.getGeneratedKeys();
                if (rs.next()){
                    idCamion = rs.getInt(1);
                }
            } catch(SQLException e){
                e.printStackTrace();
            }
            return idCamion;
        }

    // Actualiza el objeto Camion por su id
    @Override
    public boolean actualizar(Camion camion) {
        String sql = "UPDATE camion SET marca=?, modelo=?, toneladas_max=?, tanque_litros=?, consumo_litros_x_km=?, estado=? WHERE id=?";
        try (PreparedStatement ps = getConnection().prepareStatement(sql)) {

            ps.setString(1,camion.getMarca());
            ps.setString(2,camion.getModelo());
            ps.setDouble(3, camion.getToneladasmax());
            ps.setDouble(4, camion.getTanqueLitros());
            ps.setDouble(5, camion.getConsumoLitrosPorKm());
            ps.setString(6, camion.getEstado().name());
            ps.setInt(7, camion.getId());

            //Devuelve True si afecta a una o mas filas
            return ps.executeUpdate() > 0;

        } catch(SQLException e){
            e.printStackTrace();
        }
        return false;
    }

    // Elimina Camion por su id
    @Override
    public boolean eliminar(Camion camion) {
        String sql = "DELETE FROM camion WHERE id=?";
        try (PreparedStatement ps = getConnection().prepareStatement(sql)) {
                ps.setInt(1, camion.getId());
                // Devuelve True si afecto a una o mas filas
                return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    // BUSQUEDAS
    // Busqueda por id. devuelve una instancia del objeto camion. Si no lo encuentra lo devuelve null
    @Override
    public Camion buscarPorId(Integer id) {
        String sql = "SELECT * FROM camion WHERE id=?";
        Camion c = null;
        try (PreparedStatement ps = getConnection().prepareStatement(sql)) {

                ps.setInt(1, id);
                ResultSet rs = ps.executeQuery();
                if (rs.next()){
                    c = new Camion();
                    c.setId(rs.getInt("id"));
                    c.setDominio(rs.getString("dominio"));
                    c.setMarca(rs.getString("marca"));
                    c.setModelo(rs.getString("modelo"));
                    c.setToneladasmax(rs.getDouble("toneladas_max"));
                    c.setTanqueLitros(rs.getDouble("tanque_litros"));
                    c.setConsumoLitrosPorKm(rs.getDouble("consumo_litros_x_km"));
                    c.setEstado(EstadoCamion.valueOf(rs.getString("estado")));
                }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return c;
    }

    // Busqueda por id. devuelve una instancia del objeto camion. Si no lo encuentra lo devuelve null
    @Override
    public Camion buscarPorDominio(String dominio) {
        final String SQL = "SELECT * FROM camion WHERE dominio=?";
        Camion c = null;
        try (PreparedStatement ps = getConnection().prepareStatement(SQL)) {

            ps.setString(1, dominio);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    c = new Camion();
                    c.setId(rs.getInt("id"));
                    c.setDominio(rs.getString("dominio"));
                    c.setMarca(rs.getString("marca"));
                    c.setModelo(rs.getString("modelo"));
                    c.setToneladasmax(rs.getDouble("toneladas_max"));
                    c.setTanqueLitros(rs.getDouble("tanque_litros"));
                    c.setConsumoLitrosPorKm(rs.getDouble("consumo_litros_x_km"));
                    c.setEstado(EstadoCamion.valueOf(rs.getString("estado")));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return c;
    }

    // Busqueda por Estado del camion, devuelve un objeto tipo Lista
    @Override
    public List<Camion> buscarPorEstado(EstadoCamion estado) {
        final String SQL = "SELECT * FROM camion WHERE estado=?";
        List<Camion> camiones = new ArrayList<>();

        try (PreparedStatement ps = getConnection().prepareStatement(SQL)) {
            ps.setString(1, estado.name());

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Camion c = new Camion();
                    c.setId(rs.getInt("id"));
                    c.setDominio(rs.getString("dominio"));
                    c.setMarca(rs.getString("marca"));
                    c.setModelo(rs.getString("modelo"));
                    c.setToneladasmax(rs.getDouble("toneladas_max"));
                    c.setTanqueLitros(rs.getDouble("tanque_litros"));
                    c.setConsumoLitrosPorKm(rs.getDouble("consumo_litros_x_km"));
                    c.setEstado(EstadoCamion.valueOf(rs.getString("estado")));
                    camiones.add(c);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return camiones;
    }

    // Devuelve todos los camiones
    @Override
    public List<Camion> listar() {
        final String SQL = "SELECT * FROM camion";
        List<Camion> camiones = new ArrayList<>();
        try (Statement st = getConnection().createStatement();
             ResultSet rs = st.executeQuery(SQL)) {

            while (rs.next()) {
                Camion c = new Camion();
                c.setId(rs.getInt("id"));
                c.setDominio(rs.getString("dominio"));
                c.setMarca(rs.getString("marca"));
                c.setModelo(rs.getString("modelo"));
                c.setToneladasmax(rs.getDouble("toneladas_max"));
                c.setTanqueLitros(rs.getDouble("tanque_litros"));
                c.setConsumoLitrosPorKm(rs.getDouble("consumo_litros_x_km"));
                c.setEstado(EstadoCamion.valueOf(rs.getString("estado")));
                camiones.add(c);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return camiones;
    }
}
