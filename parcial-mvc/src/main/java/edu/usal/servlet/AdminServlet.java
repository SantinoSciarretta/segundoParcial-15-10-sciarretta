package edu.usal.servlet;
import edu.usal.jdbc.dominio.Usuario;
import javax.servlet.RequestDispatcher;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;

// Servlet que maneja las páginas del administrador
@WebServlet("/admin")
public class AdminServlet extends HttpServlet {

        @Override
        protected void doGet(HttpServletRequest req, HttpServletResponse resp)
                throws ServletException, IOException {

            // Toma el parametro "op" de la URL
            String op = req.getParameter("op");
            // Si no se pasa nada o se pide "home", muestra la página principal del admin
            if (op == null || op.isEmpty() || "home".equals(op)) {
                req.getRequestDispatcher("/admin/home.jsp").forward(req, resp);
            } else {
                // Si la operacion no existe, redirige a home
                resp.sendRedirect(getServletContext().getContextPath() + "/admin?op=home");
            }
        }
}
