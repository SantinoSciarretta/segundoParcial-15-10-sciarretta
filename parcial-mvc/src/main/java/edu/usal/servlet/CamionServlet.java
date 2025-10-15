package edu.usal.servlet;
import edu.usal.jdbc.dominio.EstadoCamion;
import edu.usal.jdbc.dominio.RolUsuario;
import edu.usal.jdbc.dominio.Usuario;
import edu.usal.jdbc.dominio.Camion;
import edu.usal.jdbc.servicio.CamionServicio;

import javax.servlet.RequestDispatcher;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

@WebServlet("/camiones")
public class CamionServlet extends HttpServlet {

    private final CamionServicio camionServicio = new CamionServicio();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        // Verifica sesion y que el usuario sea ADMIN
        HttpSession s = req.getSession(false);
        Usuario admin = (s != null) ? (Usuario) s.getAttribute("user") : null;
        if (admin == null || admin.getRol() == null || !"ADMIN".equals(admin.getRol().name())) {
            resp.sendRedirect(getServletContext().getContextPath() + "/login.jsp");
            return;
        }

        // Ruta por operación
        String op = req.getParameter("op");
        // Listar
        if ("listar".equalsIgnoreCase(op) || op == null) {
            try {
                List<Camion> camiones = camionServicio.listar(admin);
                req.setAttribute("camiones", camiones);
            } catch (SQLException e) {
                req.setAttribute("error", "No se pudo listar camiones.");
            }
            req.getRequestDispatcher("/admin/camiones/camiones-listar.jsp").forward(req, resp);
            return;
        }

        // Form ALTA
        if ("nuevo".equalsIgnoreCase(op)) {
            req.getRequestDispatcher("/admin/camiones/camion-alta.jsp").forward(req, resp);
            return;
        }

        // Form modificar, realiza la precarga de datos y estados
        if ("formModificar".equalsIgnoreCase(op)) {
            try {
                Integer id = Integer.parseInt(req.getParameter("id"));
                Camion camion = camionServicio.buscarPorId(admin, id);
                req.setAttribute("camion", camion);
                req.setAttribute("estados", EstadoCamion.values());
                req.getRequestDispatcher("/admin/camiones/camion-modificar.jsp").forward(req, resp);
            } catch (Exception e) {
                resp.sendRedirect(req.getContextPath() + "/camiones?op=listar&err=1");
            }
            return;
        }

        // Form baja
        if ("formBaja".equalsIgnoreCase(op)) {
            try {
                Integer id = Integer.parseInt(req.getParameter("id"));
                Camion camion = camionServicio.buscarPorId(admin, id);
                req.setAttribute("camion", camion);
                req.getRequestDispatcher("/admin/camiones/camion-baja.jsp").forward(req, resp);
            } catch (Exception e) {
                resp.sendRedirect(req.getContextPath() + "/camiones?op=listar&err=1");
            }
            return;
        }

        // si la operacion es desconocida redirige al home de admin
        resp.sendRedirect(req.getContextPath() + "/admin?op=home");
    }


    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {

        // Verifica sesion y rol
        HttpSession s = req.getSession(false);
        Usuario admin = (s != null) ? (Usuario) s.getAttribute("user") : null;
        if (admin == null || admin.getRol() == null || !"ADMIN".equals(admin.getRol().name())) {
            resp.sendRedirect(getServletContext().getContextPath() + "/login.jsp");
            return;
        }

        String op = req.getParameter("op");

        // Realiza el alta
        if ("alta".equalsIgnoreCase(op)) {
            try {
                Camion c = new Camion();
                c.setDominio(req.getParameter("dominio"));
                c.setMarca(req.getParameter("marca"));
                c.setModelo(req.getParameter("modelo"));

                String ton = req.getParameter("toneladasmax");
                if (ton != null && !ton.isBlank()) {
                    c.setToneladasmax(Double.parseDouble(ton));
                }

                String tanque = req.getParameter("tanqueLitros");
                if (tanque != null && !tanque.isBlank()) {
                    c.setTanqueLitros(Double.parseDouble(tanque));
                }

                String cons = req.getParameter("consumoLitrosPorKm");
                if (cons != null && !cons.isBlank()) {
                    c.setConsumoLitrosPorKm(Double.parseDouble(cons));
                }

                String est = req.getParameter("estado");
                if (est != null && !est.isBlank()) {
                    c.setEstado(EstadoCamion.valueOf(est));
                }

                camionServicio.altaCamion(admin, c);
                resp.sendRedirect(req.getContextPath() + "/camiones?op=listar&ok=1");
            } catch (Exception e) {
                resp.sendRedirect(req.getContextPath() + "/camiones?op=nuevo&err=1");
            }
            return;
        }

        // Realiza modificacion
        if ("modificar".equalsIgnoreCase(op)) {
            try {
                Camion c = new Camion();
                c.setId(Integer.parseInt(req.getParameter("id")));
                c.setMarca(req.getParameter("marca"));
                c.setModelo(req.getParameter("modelo"));

                String ton = req.getParameter("toneladasmax");
                if (ton != null && !ton.isBlank()) {
                    c.setToneladasmax(Double.parseDouble(ton));
                }

                String tanque = req.getParameter("tanqueLitros");
                if (tanque != null && !tanque.isBlank()) {
                    c.setTanqueLitros(Double.parseDouble(tanque));
                }

                String cons = req.getParameter("consumoLitrosPorKm");
                if (cons != null && !cons.isBlank()) {
                    c.setConsumoLitrosPorKm(Double.parseDouble(cons));
                }

                String est = req.getParameter("estado");
                if (est != null && !est.isBlank()) {
                    c.setEstado(EstadoCamion.valueOf(est));
                }

                camionServicio.modificarCamion(admin, c);
                resp.sendRedirect(req.getContextPath() + "/camiones?op=listar&ok=1");
            } catch (Exception e) {
                String id = req.getParameter("id");
                resp.sendRedirect(req.getContextPath() + "/camiones?op=formModificar&id=" + id + "&err=1");
            }
            return;
        }

        // Realiza Baja
        if ("eliminar".equalsIgnoreCase(op)) {
            try {
                Integer id = Integer.parseInt(req.getParameter("id"));
                camionServicio.eliminarCamion(admin, id);
                resp.sendRedirect(req.getContextPath() + "/camiones?op=listar&ok=1");
            } catch (Exception e) {
                resp.sendRedirect(req.getContextPath() + "/camiones?op=listar&err=1");
            }
            return;
        }

        // Por defecto vuelve al listado
        resp.sendRedirect(req.getContextPath() + "/camiones?op=listar");
    }
}