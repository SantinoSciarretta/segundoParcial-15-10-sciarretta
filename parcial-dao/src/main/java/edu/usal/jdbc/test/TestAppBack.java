package edu.usal.jdbc.test;

import edu.usal.excepciones.ServiceException;
import edu.usal.jdbc.dominio.*;
import edu.usal.jdbc.servicio.*;

import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class TestAppBack {
    // ====== Ajustá estos IDs a lo que exista en tu base ======
    private static final Integer CATEGORIA_ID = 3;   // debe existir en tabla categoria
    private static final Integer ORIGEN_ID    = 1;   // debe existir en tabla ciudad
    private static final Integer DESTINO_ID   = 2;   // debe existir en tabla ciudad
    // ==========================================================

    public static void main(String[] args) {
        // Services
        CamionServicio camionSrv = new CamionServicio();
        CategoriaServicio categoriaSrv = new CategoriaServicio();
        CiudadServicio ciudadSrv = new CiudadServicio();
        RecorridoServicio recorridoSrv = new RecorridoServicio();
        UsuarioServicio usuarioSrv = new UsuarioServicio();
        ChoferServicio choferSrv = new ChoferServicio();
        ViajeServicio viajeSrv = new ViajeServicio();

        // Usuarios “actores”
        Usuario admin = new Usuario();
        admin.setId(999); // cualquiera; no se usa en rules, solo el rol
        admin.setUsername("admin_test");
        admin.setRol(RolUsuario.ADMIN);

        // Datos de prueba
        String dniChofer = "40123456";
        String usernameChofer = "chofer.test";
        String passChofer = "1234";

        try {
            // ===== 0) Catálogo base (opcional: para ver que responde) =====
            System.out.println("Categorias disponibles:");
            categoriaSrv.listar().forEach(c ->
                    System.out.println("  - " + c.getId() + " | " + c.getCodigo() + " | " + c.getToneladasHasta())
            );

            System.out.println("\nCiudades:");
            ciudadSrv.listar().forEach(ci -> System.out.println("  - " + ci.getId() + " | " + ci.getNombre()));

            System.out.println("\nRecorridos:");
            recorridoSrv.listar().forEach(r ->
                    System.out.println("  - " + r.getId() + " | " + r.getOrigen().getId() + " -> " + r.getDestino().getId() + " | km=" + r.getKm())
            );

            // ===== 1) Alta de Camión =====
            Camion cam = new Camion();
            cam.setDominio("TEST456");
            cam.setMarca("Mercedes Benz");
            cam.setModelo("Actros");
            cam.setToneladasmax(10.0);
            cam.setTanqueLitros(600.0);
            cam.setConsumoLitrosPorKm(0.6);
            cam.setEstado(EstadoCamion.DISPONIBLE);

            Integer idCamion = camionSrv.altaCamion(admin, cam);
            System.out.println("\nCamión creado con id=" + idCamion);

            // ===== 2) Alta de Chofer (crea USUARIO + CHOFER) =====
            Chofer ch = new Chofer();
            ch.setUsername(usernameChofer);
            ch.setPassword(passChofer);
            ch.setDni(dniChofer);
            ch.setNombre("Pablo");
            ch.setApellido("Sanchez");
            ch.setTelefono("11-4000-1214");
            Categoria cat = new Categoria();
            cat.setId(CATEGORIA_ID);    // ¡debe existir!
            ch.setCategoria(cat);

            Integer idUsuarioChofer = choferSrv.altaChofer(admin, ch);
            System.out.println("Chofer creado con idUsuario=" + idUsuarioChofer);

            // Usuario “logueado” para acciones de chofer
            Usuario usrChofer = new Usuario();
            usrChofer.setId(idUsuarioChofer);
            usrChofer.setUsername(usernameChofer);
            usrChofer.setPassword(passChofer);
            usrChofer.setRol(RolUsuario.CHOFER);

            // ===== 3) Listar camiones aptos para ese chofer =====
            List<Camion> aptos = viajeSrv.listarCamionesDisponiblesParaChofer(admin, idUsuarioChofer);
            System.out.println("\nCamiones aptos para chofer " + idUsuarioChofer + ":");
            aptos.forEach(a -> System.out.println("  - id=" + a.getId() + " dominio=" + a.getDominio()));

            // ===== 4) Crear viaje pendiente (dniChofer + camion + origen/destino) =====
            Integer idViaje = viajeSrv.crearViajePendiente(admin, dniChofer, idCamion, ORIGEN_ID, DESTINO_ID);
            System.out.println("\nViaje PENDIENTE creado id=" + idViaje);

            // Ver “mis viajes” del chofer
            System.out.println("\nMis viajes (CHOFER):");
            printViajes(viajeSrv.verMisViajes(usrChofer));

            // ===== 5) Iniciar viaje (como chofer) =====
            boolean ini = viajeSrv.iniciar(usrChofer, idViaje);
            System.out.println("\nViaje iniciado? " + ini);

            // Ver “mis viajes” luego de iniciar
            System.out.println("\nMis viajes después de iniciar:");
            printViajes(viajeSrv.verMisViajes(usrChofer));

            // ===== 6) Finalizar viaje (como chofer) =====
            boolean fin = viajeSrv.finalizar(usrChofer, idViaje);
            System.out.println("\nViaje finalizado? " + fin);

            // Ver “mis viajes” luego de finalizar
            System.out.println("\nMis viajes después de finalizar:");
            printViajes(viajeSrv.verMisViajes(usrChofer));

            // ===== 7) Listados extra =====
            System.out.println("\nListado de camiones (cualquiera):");
            camionSrv.listar(admin).forEach(ca ->
                    System.out.println("  - id=" + ca.getId() + " dominio=" + ca.getDominio() + " estado=" + ca.getEstado())
            );

        } catch (ServiceException se) {
            System.err.println("ERROR de negocio: " + se.getMessage());
        } catch (SQLException sqle) {
            System.err.println("ERROR SQL: " + sqle.getMessage());
            sqle.printStackTrace();
        }
    }

    private static void printViajes(List<Viaje> viajes) {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        for (Viaje v : viajes) {
            String fa = v.getFechaAsignacion() != null ? v.getFechaAsignacion().format(fmt) : "-";
            String fi = v.getFechaInicio() != null ? v.getFechaInicio().format(fmt) : "-";
            String ff = v.getFechaFin() != null ? v.getFechaFin().format(fmt) : "-";
            System.out.println("  - id=" + v.getId()
                    + " choferId=" + (v.getChofer() != null ? v.getChofer().getId() : "-")
                    + " camionId=" + (v.getCamion() != null ? v.getCamion().getId() : "-")
                    + " recorridoId=" + (v.getRecorrido() != null ? v.getRecorrido().getId() : "-")
                    + " estado=" + v.getEstado()
                    + " | asignado=" + fa + " inicio=" + fi + " fin=" + ff
                    + " | kmEst=" + v.getKmEstimados()
                    + " diasEst=" + v.getDiasEstimados()
                    + " tanquesEst=" + v.getTanquesEstimados()
            );
        }
    }
}

