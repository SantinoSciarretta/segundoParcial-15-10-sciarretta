package edu.usal.servlet;

import edu.usal.jdbc.dominio.Usuario;
import edu.usal.jdbc.dominio.Viaje;
import edu.usal.jdbc.dominio.RolUsuario;
import edu.usal.jdbc.servicio.ViajeServicio;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

// Servlet que maneja las acciones del chofer sobre sus viajes
// Permite ver los viajes asignados e iniciar/finalizar un viaje
@WebServlet("/mis-viajes")
public class MisViajesServlet extends HttpServlet {

    // Servicio que contiene la logica de negocio de los viajes
    private final ViajeServicio viajeServicio = new ViajeServicio();


    //mostrar los viajes del chofer logueado
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        // Recupera la sesión actual y el usuario logueado
        HttpSession s = req.getSession(false);
        Usuario chofer = (s != null) ? (Usuario) s.getAttribute("user") : null;
        // Si no hay sesion o el usuario no es chofer, redirige al login
        if (chofer == null || chofer.getRol() == null || !"CHOFER".equals(chofer.getRol().name())) {
            resp.sendRedirect(getServletContext().getContextPath() + "/login.jsp");
            return;
        }

        // Carga los viajes del chofer desde el servicio
        try {
            List<Viaje> viajes = viajeServicio.verMisViajes(chofer);
            req.setAttribute("viajes", viajes);
        } catch (SQLException e) {
            req.setAttribute("error", "No se pudieron cargar tus viajes.");
        }
        req.getRequestDispatcher("/chofer/mis-viajes.jsp").forward(req, resp);
    }

    // iniciar o finalizar un viaje
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        // Verifica que haya sesion activa y que el usuario sea chofer
        HttpSession s = req.getSession(false);
        Usuario chofer = (s != null) ? (Usuario) s.getAttribute("user") : null;
        if (chofer == null || chofer.getRol() == null || !"CHOFER".equals(chofer.getRol().name())) {
            resp.sendRedirect(getServletContext().getContextPath() + "/login.jsp");
            return;
        }

        // Lee los parametros enviados desde el formulario
        String op = req.getParameter("op"); // puede ser "iniciar" o "finalizar"
        String idStr = req.getParameter("id");

        // Si falta algún parámetro, redirige con error
        if (op == null || idStr == null) {
            resp.sendRedirect(req.getContextPath() + "/mis-viajes?err=1");
            return;
        }

        // Segun la acción elegida, llama al  correspondiente del servicio
        try {
            Integer idViaje = Integer.parseInt(idStr);

            switch (op.toLowerCase()) {
                case "iniciar":
                    // Cambia el estado del viaje a EN_CURSO y guarda la fecha de inicio
                    viajeServicio.iniciar(chofer, idViaje);
                    resp.sendRedirect(req.getContextPath() + "/mis-viajes?ok=1");
                    return;
                case "finalizar":
                    // Cambia el estado del viaje a FINALIZADO y guarda la fecha de fin
                    viajeServicio.finalizar(chofer, idViaje);
                    resp.sendRedirect(req.getContextPath() + "/mis-viajes?ok=1");
                    return;
                default:
                    // Si la operación no es válida, redirige con error
                    resp.sendRedirect(req.getContextPath() + "/mis-viajes?err=1");
                    return;
            }
        } catch (Exception e) {
            // Puede fallar por estado inválido, viaje de otro chofer, etc.
            resp.sendRedirect(req.getContextPath() + "/mis-viajes?err=1");
        }
    }
}