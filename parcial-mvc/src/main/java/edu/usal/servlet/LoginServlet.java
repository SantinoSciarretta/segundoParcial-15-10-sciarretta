package edu.usal.servlet;

import edu.usal.jdbc.dominio.Usuario;
import edu.usal.jdbc.dominio.RolUsuario;
import edu.usal.jdbc.servicio.UsuarioServicio;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    private final UsuarioServicio usuarioServicio = new UsuarioServicio();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        // Muestra el formulario
        req.getRequestDispatcher("/login.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        // Leo los inputs del form
        String username = req.getParameter("username");
        String password = req.getParameter("password");
        String recordar = req.getParameter("remember");

        try {
            Usuario u = usuarioServicio.login(username, password);
            // Guardo sesion
            HttpSession s = req.getSession(true);
            s.setAttribute("user", u);
            s.setAttribute("rol", u.getRol().name());

            // COOKIES
            // recordar usuario (si lo tildan)
            if ("on".equalsIgnoreCase(recordar)) {
                Cookie ckUser = new Cookie("remember.username", username);
                ckUser.setMaxAge(7 * 24 * 60 * 60); // 7 días
                resp.addCookie(ckUser);
            } else {
                // si no lo tildan, la borro
                Cookie ckUser = new Cookie("remember.username", "");
                ckUser.setMaxAge(0);
                resp.addCookie(ckUser);
            }

            //guardo la última fecha/hora de login
            // last_login (siempre)
            String ahora = java.time.LocalDateTime.now().withNano(0).toString().replace('T',' ');
            Cookie ckLast = new Cookie("last.login", java.net.URLEncoder.encode(ahora, "UTF-8"));
            ckLast.setMaxAge(7 * 24 * 60 * 60);
            resp.addCookie(ckLast);

            // Redirecciono por rol
            if (u.getRol() == RolUsuario.ADMIN) {
                resp.sendRedirect(req.getContextPath() + "/admin?op=home");
            } else {
                resp.sendRedirect(req.getContextPath() + "/mis-viajes");
            }

        } catch (Exception e) {
            // Si falla la autenticacion manda a una pagina de error
            resp.sendRedirect(req.getContextPath() + "/login-error.jsp?code=invalid");
        }
    }
}





