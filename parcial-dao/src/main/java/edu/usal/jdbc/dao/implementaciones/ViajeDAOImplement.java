package edu.usal.jdbc.dao.implementaciones;

import edu.usal.jdbc.dao.interfaces.ViajeDAOInterface;
import edu.usal.jdbc.dominio.*;
import edu.usal.jdbc.util.MySQLConnection;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class ViajeDAOImplement implements ViajeDAOInterface {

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


    @Override
    public Integer insertar(Viaje viaje) {
        // Inserta un viaje y devuelve el id generado (null si falla)
        final String SQL = "INSERT INTO viaje (id_chofer, id_camion, id_recorrido, estado, fecha_asignacion, fecha_inicio, fecha_fin, " +
                        " dias_estimados, tanques_estimados, km_estimados) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        Integer idViaje = null;
        try (PreparedStatement ps = getConnection().prepareStatement(SQL, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, viaje.getChofer().getId()); // id_usuario del chofer
            ps.setInt(2, viaje.getCamion().getId());
            ps.setInt(3, viaje.getRecorrido().getId());
            ps.setString(4, viaje.getEstado().name());
            ps.setObject(5, viaje.getFechaAsignacion()); // LocalDateTime
            ps.setObject(6, viaje.getFechaInicio());
            ps.setObject(7, viaje.getFechaFin());
            ps.setInt(8, viaje.getDiasEstimados());
            ps.setInt(9, viaje.getTanquesEstimados());
            ps.setInt(10, viaje.getKmEstimados());

            ps.executeUpdate();
            // Recupera la key generada (id)
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()){
                    idViaje = rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return idViaje;
    }

    @Override
    public boolean actualizar(Viaje v) {
        // Actualiza todos los campos del viaje por id
        final String SQL = "UPDATE viaje SET id_chofer=?, id_camion=?, id_recorrido=?, estado=?, " +
                        "fecha_asignacion=?, fecha_inicio=?, fecha_fin=?, dias_estimados=?, tanques_estimados=?, km_estimados=? " +
                        "WHERE id=?";
        try (PreparedStatement ps = getConnection().prepareStatement(SQL)) {

            ps.setInt(1, v.getChofer().getId());
            ps.setInt(2, v.getCamion().getId());
            ps.setInt(3, v.getRecorrido().getId());
            ps.setString(4, v.getEstado().name());
            ps.setObject(5, v.getFechaAsignacion()); // LocalDateTime
            ps.setObject(6, v.getFechaInicio());
            ps.setObject(7, v.getFechaFin());
            ps.setInt(8, v.getDiasEstimados());
            ps.setInt(9, v.getTanquesEstimados());
            ps.setInt(10, v.getKmEstimados());
            ps.setInt(11, v.getId());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    @Override
    public boolean eliminar(Integer id) {
        // Elimina un viaje por id
        final String SQL = "DELETE FROM viaje WHERE id=?";
        try (PreparedStatement ps = getConnection().prepareStatement(SQL)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }


    @Override
    public Viaje buscarPorId(Integer id) {
        // Busca un viaje por id y mapea sus referencias por id
        final String SQL = "SELECT id, id_chofer, id_camion, id_recorrido, estado,fecha_asignacion, fecha_inicio, fecha_fin, dias_estimados, tanques_estimados, km_estimados " +
                        "FROM viaje WHERE id=?";
        Viaje v = null;

        try (PreparedStatement ps = getConnection().prepareStatement(SQL)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    v = new Viaje();
                    v.setId(rs.getInt("id"));

                    Chofer ch = new Chofer();
                    ch.setId(rs.getInt("id_chofer"));
                    v.setChofer(ch);

                    Camion ca = new Camion();
                    ca.setId(rs.getInt("id_camion"));
                    v.setCamion(ca);

                    Recorrido re = new Recorrido();
                    re.setId(rs.getInt("id_recorrido"));
                    v.setRecorrido(re);

                    v.setEstado(EstadoViaje.valueOf(rs.getString("estado")));
                    v.setFechaAsignacion(rs.getObject("fecha_asignacion", LocalDateTime.class));
                    v.setFechaInicio(rs.getObject("fecha_inicio", LocalDateTime.class));
                    v.setFechaFin(rs.getObject("fecha_fin", LocalDateTime.class));

                    v.setDiasEstimados(rs.getInt("dias_estimados"));
                    v.setTanquesEstimados(rs.getInt("tanques_estimados"));
                    v.setKmEstimados(rs.getInt("km_estimados"));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return v;
    }

    @Override
    public List<Viaje> buscarPorChofer(Integer idChofer) {
        final String SQL = "{ CALL sp_viaje_por_chofer(?) }";
        List<Viaje> lista = new ArrayList<>();
        try (CallableStatement cs = getConnection().prepareCall(SQL)) {
            System.out.println("[DAO] buscarPorChofer param=" + idChofer);
            cs.setInt(1, idChofer);
            try (ResultSet rs = cs.executeQuery()) {
                while (rs.next()) {
                    Viaje v = new Viaje();
                    v.setId(rs.getInt("viaje_id"));
                    String ev = rs.getString("viaje_estado");
                    if (ev != null) v.setEstado(EstadoViaje.valueOf(ev));

                    v.setFechaAsignacion(rs.getObject("fecha_asignacion", LocalDateTime.class));
                    v.setFechaInicio(rs.getObject("fecha_inicio", LocalDateTime.class));
                    v.setFechaFin(rs.getObject("fecha_fin", LocalDateTime.class));


                    v.setDiasEstimados(rs.getInt("dias_estimados"));
                    v.setTanquesEstimados(rs.getInt("tanques_estimados"));
                    v.setKmEstimados(rs.getInt("km_estimados"));

                    Chofer ch = new Chofer();
                    ch.setId(rs.getInt("chofer_id"));
                    ch.setDni(rs.getString("chofer_dni"));
                    ch.setNombre(rs.getString("chofer_nombre"));
                    ch.setApellido(rs.getString("chofer_apellido"));
                    v.setChofer(ch);

                    Camion ca = new Camion();
                    ca.setId(rs.getInt("camion_id"));
                    ca.setDominio(rs.getString("camion_dominio"));
                    ca.setMarca(rs.getString("camion_marca"));
                    ca.setModelo(rs.getString("camion_modelo"));
                    v.setCamion(ca);

                    Ciudad origen = new Ciudad(); origen.setId(rs.getInt("origen_id"));
                    origen.setNombre(rs.getString("origen_nombre"));
                    Ciudad destino = new Ciudad(); destino.setId(rs.getInt("destino_id"));
                    destino.setNombre(rs.getString("destino_nombre"));
                    Recorrido r = new Recorrido(); r.setId(rs.getInt("recorrido_id"));
                    r.setKm(rs.getInt("recorrido_km"));
                    r.setOrigen(origen); r.setDestino(destino);
                    v.setRecorrido(r);

                    lista.add(v);
                }
            }
            System.out.println("[DAO] buscarPorChofer size=" + lista.size());
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista;
    }


    @Override
    public List<Viaje> buscarPorEstado(EstadoViaje estado) {
        // Lista viajes filtrando por estado
        final String SQL = "SELECT id, id_chofer, id_camion, id_recorrido, estado, " +
                "fecha_asignacion, fecha_inicio, fecha_fin, dias_estimados, tanques_estimados, km_estimados " +
                "FROM viaje WHERE estado=? ORDER BY id DESC";
        List<Viaje> lista = new ArrayList<>();

        try (PreparedStatement ps = getConnection().prepareStatement(SQL)) {
            ps.setString(1, estado.name());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Viaje v = new Viaje();
                    v.setId(rs.getInt("id"));

                    Chofer ch = new Chofer(); ch.setId(rs.getInt("id_chofer")); v.setChofer(ch);
                    Camion ca = new Camion(); ca.setId(rs.getInt("id_camion")); v.setCamion(ca);
                    Recorrido re = new Recorrido(); re.setId(rs.getInt("id_recorrido")); v.setRecorrido(re);

                    v.setEstado(EstadoViaje.valueOf(rs.getString("estado")));
                    v.setFechaAsignacion(rs.getObject("fecha_asignacion", LocalDateTime.class));
                    v.setFechaInicio(rs.getObject("fecha_inicio", LocalDateTime.class));
                    v.setFechaFin(rs.getObject("fecha_fin", LocalDateTime.class));
                    v.setDiasEstimados(rs.getInt("dias_estimados"));
                    v.setTanquesEstimados(rs.getInt("tanques_estimados"));
                    try { v.setKmEstimados(rs.getInt("km_estimados")); } catch (SQLException ignore) {}
                    lista.add(v);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista;
    }

    @Override
    public Viaje buscarEnCursoPorChofer(Integer idChofer) {
        // Devuelve el viaje EN_CURSO de un chofer (o null si no hay)
        final String SQL = "SELECT id, id_chofer, id_camion, id_recorrido, estado, " +
                "fecha_asignacion, fecha_inicio, fecha_fin, dias_estimados, tanques_estimados, km_estimados " +
                "FROM viaje WHERE id_chofer=? AND estado=?";
        Viaje v = null;

        try (PreparedStatement ps = getConnection().prepareStatement(SQL)) {
            ps.setInt(1, idChofer);
            ps.setString(2, EstadoViaje.EN_CURSO.name());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    v = new Viaje();
                    v.setId(rs.getInt("id"));

                    Chofer ch = new Chofer(); ch.setId(rs.getInt("id_chofer")); v.setChofer(ch);
                    Camion ca = new Camion(); ca.setId(rs.getInt("id_camion")); v.setCamion(ca);
                    Recorrido re = new Recorrido(); re.setId(rs.getInt("id_recorrido")); v.setRecorrido(re);

                    v.setEstado(EstadoViaje.valueOf(rs.getString("estado")));
                    v.setFechaAsignacion(rs.getObject("fecha_asignacion", LocalDateTime.class));
                    v.setFechaInicio(rs.getObject("fecha_inicio", LocalDateTime.class));
                    v.setFechaFin(rs.getObject("fecha_fin", LocalDateTime.class));

                    v.setDiasEstimados(rs.getInt("dias_estimados"));
                    v.setTanquesEstimados(rs.getInt("tanques_estimados"));
                    try { v.setKmEstimados(rs.getInt("km_estimados")); } catch (SQLException ignore) {}
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return v;
    }

    @Override
    public Viaje buscarEnCursoPorCamion(Integer idCamion) {
        // Devuelve el viaje EN_CURSO de un camión (o null si no hay)
        final String SQL = "SELECT id, id_chofer, id_camion, id_recorrido, estado, " +
                "fecha_asignacion, fecha_inicio, fecha_fin, dias_estimados, tanques_estimados, km_estimados " +
                "FROM viaje WHERE id_camion=? AND estado=?";
        Viaje v = null;

        try (PreparedStatement ps = getConnection().prepareStatement(SQL)) {
            ps.setInt(1, idCamion);
            ps.setString(2, EstadoViaje.EN_CURSO.name());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    v = new Viaje();
                    v.setId(rs.getInt("id"));

                    Chofer ch = new Chofer(); ch.setId(rs.getInt("id_chofer")); v.setChofer(ch);
                    Camion ca = new Camion(); ca.setId(rs.getInt("id_camion")); v.setCamion(ca);
                    Recorrido re = new Recorrido(); re.setId(rs.getInt("id_recorrido")); v.setRecorrido(re);

                    v.setEstado(EstadoViaje.valueOf(rs.getString("estado")));
                    v.setFechaAsignacion(rs.getObject("fecha_asignacion", LocalDateTime.class));
                    v.setFechaInicio(rs.getObject("fecha_inicio", LocalDateTime.class));
                    v.setFechaFin(rs.getObject("fecha_fin", LocalDateTime.class));

                    v.setDiasEstimados(rs.getInt("dias_estimados"));
                    v.setTanquesEstimados(rs.getInt("tanques_estimados"));
                    try { v.setKmEstimados(rs.getInt("km_estimados")); } catch (SQLException ignore) {}
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return v;
    }


    @Override
    public boolean actualizarInicio(Integer id, LocalDateTime inicio) {
        // Pasa un viaje de PENDIENTE a EN_CURSO y setea fecha_inicio
        final String SQL = "UPDATE viaje SET estado=?, fecha_inicio=? WHERE id=? AND estado=?";
        try (PreparedStatement ps = getConnection().prepareStatement(SQL)) {
            ps.setString(1, EstadoViaje.EN_CURSO.name());
            ps.setObject(2, inicio);
            ps.setInt(3, id);
            ps.setString(4, EstadoViaje.PENDIENTE.name());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    @Override
    public boolean actualizarFin(Integer id, LocalDateTime fin) {
        // Pasa un viaje de EN_CURSO a FINALIZADO y setea fecha_fin
        final String SQL = "UPDATE viaje SET estado=?, fecha_fin=? WHERE id=? AND estado=?";
        try (PreparedStatement ps = getConnection().prepareStatement(SQL)) {
            ps.setString(1, EstadoViaje.FINALIZADO.name());
            ps.setObject(2, fin);
            ps.setInt(3, id);
            ps.setString(4, EstadoViaje.EN_CURSO.name());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    @Override
    public boolean cancelar(Integer id) {
        // Marca un viaje como CANCELADO siempre que no esté FINALIZADO
        final String SQL = "UPDATE viaje SET estado=? WHERE id=? AND estado<>?";
        try (PreparedStatement ps = getConnection().prepareStatement(SQL)) {
            ps.setString(1, EstadoViaje.CANCELADO.name());
            ps.setInt(2, id);
            ps.setString(3, EstadoViaje.FINALIZADO.name());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }


    @Override
    public boolean existeEnCursoPorChofer(Integer idChofer) {
        // Chequea si un chofer tiene algún viaje EN_CURSO
        final String SQL = "SELECT 1 FROM viaje WHERE id_chofer=? AND estado=? LIMIT 1";
        try (PreparedStatement ps = getConnection().prepareStatement(SQL)) {
            ps.setInt(1, idChofer);
            ps.setString(2, EstadoViaje.EN_CURSO.name());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    @Override
    public boolean existeEnCursoPorCamion(Integer idCamion) {
        // Chequea si un camion tiene algún viaje EN_CURSO
        final String SQL = "SELECT 1 FROM viaje WHERE id_camion=? AND estado=? LIMIT 1";
        try (PreparedStatement ps = getConnection().prepareStatement(SQL)) {
            ps.setInt(1, idCamion);
            ps.setString(2, EstadoViaje.EN_CURSO.name());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }


    // Listo todos los viajes usando un Stored Procedure
    @Override
    public List<Viaje> listar() {
        final String SQL = "{ CALL sp_viaje_listar() }";
        List<Viaje> viajes = new ArrayList<>();

        try (CallableStatement cs = getConnection().prepareCall(SQL);
             ResultSet rs = cs.executeQuery()) {

            while (rs.next()) {
                Viaje v = new Viaje();

                // Viaje
                v.setId(rs.getInt("viaje_id"));
                String ev = rs.getString("viaje_estado");
                if (ev != null){
                    v.setEstado(EstadoViaje.valueOf(ev));
                }
                Timestamp tsAsig = rs.getTimestamp("fecha_asignacion");
                Timestamp tsIni  = rs.getTimestamp("fecha_inicio");
                Timestamp tsFin  = rs.getTimestamp("fecha_fin");
                if (tsAsig != null) {
                    v.setFechaAsignacion(tsAsig.toLocalDateTime());
                } else {
                    v.setFechaAsignacion(null);
                }
                if (tsIni != null) {
                    v.setFechaInicio(tsIni.toLocalDateTime());
                } else {
                    v.setFechaInicio(null);
                }
                if (tsFin != null) {
                    v.setFechaFin(tsFin.toLocalDateTime());
                } else {
                    v.setFechaFin(null);
                }
                v.setDiasEstimados(rs.getInt("dias_estimados"));
                v.setTanquesEstimados(rs.getInt("tanques_estimados"));
                v.setKmEstimados(rs.getInt("km_estimados"));
                // Chofer
                Chofer ch = new Chofer();
                ch.setId(rs.getInt("chofer_id"));
                ch.setDni(rs.getString("chofer_dni"));
                ch.setNombre(rs.getString("chofer_nombre"));
                ch.setApellido(rs.getString("chofer_apellido"));
                v.setChofer(ch);
                // Camion
                Camion ca = new Camion();
                ca.setId(rs.getInt("camion_id"));
                ca.setDominio(rs.getString("camion_dominio"));
                ca.setMarca(rs.getString("camion_marca"));
                ca.setModelo(rs.getString("camion_modelo"));
                ca.setToneladasmax(rs.getDouble("camion_toneladas_max"));
                ca.setTanqueLitros(rs.getDouble("camion_tanque_litros"));
                ca.setConsumoLitrosPorKm(rs.getDouble("camion_consumo_x_km"));
                String ec = rs.getString("camion_estado");
                if (ec != null){
                    ca.setEstado(EstadoCamion.valueOf(ec));
                }
                v.setCamion(ca);
                // Recorrido y Ciudades
                Ciudad origen = new Ciudad();
                origen.setId(rs.getInt("origen_id"));
                origen.setNombre(rs.getString("origen_nombre"));

                Ciudad destino = new Ciudad();
                destino.setId(rs.getInt("destino_id"));
                destino.setNombre(rs.getString("destino_nombre"));

                Recorrido r = new Recorrido();
                r.setId(rs.getInt("recorrido_id"));
                r.setKm(rs.getInt("recorrido_km"));
                r.setOrigen(origen);
                r.setDestino(destino);
                v.setRecorrido(r);

                viajes.add(v);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return viajes;
    }

}
