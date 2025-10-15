package edu.usal.servlet;
import edu.usal.jdbc.dominio.Usuario;
import edu.usal.jdbc.dominio.Chofer;
import edu.usal.jdbc.servicio.ChoferServicio;

import javax.servlet.RequestDispatcher;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

@WebServlet("/choferes")
public class ChoferServlet extends HttpServlet{
    private final ChoferServicio choferServicio = new ChoferServicio();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        HttpSession s = req.getSession(false);
        Usuario admin = (s != null) ? (Usuario) s.getAttribute("user") : null;
        if (admin == null || admin.getRol() == null || !"ADMIN".equals(admin.getRol().name())) {
            resp.sendRedirect(getServletContext().getContextPath() + "/login.jsp");
            return;
        }

        String op = req.getParameter("op");
        if ("listar".equals(op)) {
            try {
                List<Chofer> choferes = choferServicio.listar(admin);
                req.setAttribute("choferes", choferes);
            } catch (SQLException e) {
                req.setAttribute("error", "No se pudo listar choferes.");
            }
            req.getRequestDispatcher("/admin/choferes/choferes-listar.jsp").forward(req, resp);
            return;
        }


        if ("buscarPorDni".equalsIgnoreCase(op)) {
            String dni = req.getParameter("dni");
            try {
                Chofer c = choferServicio.verMiPerfil(admin);
            } catch (SQLException e) {
                req.setAttribute("error", "Hubo un problema buscando por DNI.");
            }
            req.getRequestDispatcher("/admin/choferes/choferes-listar.jsp").forward(req, resp);
            return;
        }

        // FORM ALTA
        if ("nuevo".equalsIgnoreCase(op)) {
            req.getRequestDispatcher("/admin/choferes/chofer-alta.jsp").forward(req, resp);
            return;
        }

        if ("formModificar".equalsIgnoreCase(op)) {
            Integer id = Integer.parseInt(req.getParameter("id"));
            try {
                Chofer ch = choferServicio.buscarPorIdUsuario(admin, id);
                req.setAttribute("chofer", ch); // lo usa el JSP para precargar
                req.getRequestDispatcher("/admin/choferes/chofer-modificar.jsp").forward(req, resp);
            } catch (SQLException e) {
                resp.sendRedirect(req.getContextPath() + "/choferes?op=listar&err=1");
            }
            return;
        }


        if ("formBaja".equalsIgnoreCase(op)) {
            Integer id = Integer.parseInt(req.getParameter("id"));
            try {
                Chofer ch = choferServicio.buscarPorIdUsuario(admin, id);
                req.setAttribute("chofer", ch);
                req.getRequestDispatcher("/admin/choferes/chofer-baja.jsp").forward(req, resp);
            } catch (SQLException e) {
                resp.sendRedirect(req.getContextPath() + "/choferes?op=listar&err=1");
            }
            return;
        }


        // operacion desconocida devuelve al home
        resp.sendRedirect(req.getContextPath() + "/admin?op=home");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        HttpSession s = req.getSession(false);
        Usuario admin = (s != null) ? (Usuario) s.getAttribute("user") : null;
        if (admin == null || admin.getRol() == null || !"ADMIN".equals(admin.getRol().name())) {
            resp.sendRedirect(getServletContext().getContextPath() + "/login.jsp");
            return;
        }

        String op = req.getParameter("op");

        // ALTA
        if ("alta".equalsIgnoreCase(op)) {
            try {
                Chofer ch = new Chofer();
                ch.setDni(req.getParameter("dni"));
                ch.setNombre(req.getParameter("nombre"));
                ch.setApellido(req.getParameter("apellido"));
                ch.setTelefono(req.getParameter("telefono"));
                ch.setUsername(req.getParameter("username"));
                ch.setPassword(req.getParameter("password"));
                String categoriaId = req.getParameter("categoriaId");
                if (categoriaId != null && !categoriaId.isBlank()) {
                    edu.usal.jdbc.dominio.Categoria cat = new edu.usal.jdbc.dominio.Categoria();
                    cat.setId(Integer.parseInt(categoriaId));
                    ch.setCategoria(cat);
                }

                choferServicio.altaChofer(admin, ch);
                resp.sendRedirect(req.getContextPath() + "/choferes?op=listar&ok=1");
            } catch (Exception e) {
                resp.sendRedirect(req.getContextPath() + "/choferes?op=nuevo&err=1");
            }
            return;
        }

        // MODIFICAR
        if ("modificar".equalsIgnoreCase(op)) {
            try {
                Chofer ch = new Chofer();
                ch.setId(Integer.parseInt(req.getParameter("id")));
                ch.setDni(req.getParameter("dni"));
                ch.setNombre(req.getParameter("nombre"));
                ch.setApellido(req.getParameter("apellido"));
                ch.setTelefono(req.getParameter("telefono"));
                String categoriaId = req.getParameter("categoriaId");
                if (categoriaId != null && !categoriaId.isBlank()) {
                    edu.usal.jdbc.dominio.Categoria cat = new edu.usal.jdbc.dominio.Categoria();
                    cat.setId(Integer.parseInt(categoriaId));
                    ch.setCategoria(cat);
                }
                choferServicio.actualizarChofer(admin, ch);
                resp.sendRedirect(req.getContextPath() + "/choferes?op=listar&ok=1");
            } catch (Exception e) {
                String id = req.getParameter("id");
                resp.sendRedirect(req.getContextPath() + "/choferes?op=formModificar&id=" + id + "&err=1");
            }
            return;
        }

        // ELIMINAR
        if ("eliminar".equalsIgnoreCase(op)) {
            try {
                Integer id = Integer.parseInt(req.getParameter("id"));
                choferServicio.eliminarChofer(admin, id);
                resp.sendRedirect(req.getContextPath() + "/choferes?op=listar&ok=1");
            } catch (Exception e) {
                resp.sendRedirect(req.getContextPath() + "/choferes?op=listar&err=1");
            }
            return;
        }
        resp.sendRedirect(req.getContextPath() + "/choferes?op=listar");
    }
}