package edu.usal.servlet;

import edu.usal.jdbc.dominio.*;
import edu.usal.jdbc.servicio.ViajeServicio;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;


// Servlet que maneja todas las operaciones del administrador sobre los viajes.
// Permite listar, crear y cancelar viajes.
@WebServlet("/viajes")
public class ViajeServlet extends HttpServlet {

    private final ViajeServicio viajeServicio = new ViajeServicio();

    // Mostrar vistas (listar, alta, baja, etc.)
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        // Verifica si hay sesión activa y que el usuario sea ADMIN
        HttpSession s = req.getSession(false);
        Usuario admin = (s != null) ? (Usuario) s.getAttribute("user") : null;
        if (admin == null || admin.getRol() == null || !"ADMIN".equals(admin.getRol().name())) {
            resp.sendRedirect(getServletContext().getContextPath() + "/login.jsp");
            return;
        }

        String op = req.getParameter("op");
        // Listar viajes
        if (op == null || "listar".equalsIgnoreCase(op)) {
            try {
                List<Viaje> viajes = viajeServicio.listarTodos(admin);
                req.setAttribute("viajes", viajes);
            } catch (SQLException e) {
                req.setAttribute("error", "No se pudo listar viajes.");
            }
            // Redirige a la vista JSP con la lista de viajes
            req.getRequestDispatcher("/admin/viajes/viajes-listar.jsp").forward(req, resp);
            return;
        }

        // Formulario ALTA
        if ("nuevo".equalsIgnoreCase(op)) {
            // primer paso solo mostrar campo DNI
            req.getRequestDispatcher("/admin/viajes/viaje-alta.jsp").forward(req, resp);
            return;
        }

        // Formulario BAJA (cancelar viaje)
        if ("formBaja".equalsIgnoreCase(op)) {
            try {
                Integer id = Integer.parseInt(req.getParameter("id"));
                Viaje v = viajeServicio.buscarPorId(admin, id);
                req.setAttribute("viaje", v);
                req.getRequestDispatcher("/admin/viajes/viaje-baja.jsp").forward(req, resp);
            } catch (Exception e) {
                // Si falla vuelve al listado con error
                resp.sendRedirect(req.getContextPath() + "/viajes?op=listar&err=1");
            }
            return;
        }

        // Si la operación no es reconocida, vuelve al home del admin
        resp.sendRedirect(req.getContextPath() + "/admin?op=home");
    }

    // Ejecutar acciones (alta, cancelar, buscar chofer)
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        // Verifica sesión y rol ADMIN
        HttpSession s = req.getSession(false);
        Usuario admin = (s != null) ? (Usuario) s.getAttribute("user") : null;
        if (admin == null || admin.getRol() == null || !"ADMIN".equals(admin.getRol().name())) {
            resp.sendRedirect(getServletContext().getContextPath() + "/login.jsp");
            return;
        }

        String op = req.getParameter("op");

        //Buscar Chofer (segundo paso del alta)
        // Recibe el DNI del chofer, busca sus camiones disponibles y las ciudades
        if ("buscarChofer".equalsIgnoreCase(op)) {
            String dni = req.getParameter("dni");
            try {
                // Traigo camiones aptos para la categoría del chofer y libres
                List<Camion> camiones = viajeServicio.listarCamionesDisponiblesParaChoferDNI(admin, dni);
                // Traigo ciudades para combos
                List<Ciudad> ciudades = viajeServicio.listarCiudades(admin);

                // Envía los datos al JSP para continuar con la carga del viaje
                req.setAttribute("dniChofer", dni);
                req.setAttribute("camiones", camiones);
                req.setAttribute("ciudades", ciudades);
                req.getRequestDispatcher("/admin/viajes/viaje-alta.jsp").forward(req, resp);
            } catch (Exception e) {
                // Si no existe el chofer, vuelve al formulario inicial con mensaje
                resp.sendRedirect(req.getContextPath() + "/viajes?op=nuevo&err=chofer");
            }
            return;
        }

        //Alta de Viaje
        if ("alta".equalsIgnoreCase(op)) {
            String dni = req.getParameter("dniChofer");
            String idCamion = req.getParameter("camionId");
            String idOrigen = req.getParameter("origenId");
            String idDestino = req.getParameter("destinoId");

            try {
                Integer id = viajeServicio.crearViajePendiente(
                        admin,
                        dni,
                        Integer.parseInt(idCamion),
                        Integer.parseInt(idOrigen),
                        Integer.parseInt(idDestino)
                );
                resp.sendRedirect(req.getContextPath() + "/viajes?op=listar&ok=1");
            } catch (Exception e) {
                // Si algo falló en la creación, volvemos para reintentar
                resp.sendRedirect(req.getContextPath() + "/viajes?op=nuevo&err=alta");
            }
            return;
        }

        if ("cancelar".equalsIgnoreCase(op)) {
            try {
                Integer id = Integer.parseInt(req.getParameter("id"));
                viajeServicio.cancelar(admin, id);
                resp.sendRedirect(req.getContextPath() + "/viajes?op=listar&ok=1");
            } catch (Exception e) {
                resp.sendRedirect(req.getContextPath() + "/viajes?op=listar&err=1");
            }
            return;
        }

        resp.sendRedirect(req.getContextPath() + "/viajes?op=listar");
    }
}
