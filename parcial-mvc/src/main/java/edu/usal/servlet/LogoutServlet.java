package edu.usal.servlet;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;

@WebServlet("/logout")
public class LogoutServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        if (req.getSession(false) != null) {
            req.getSession(false).invalidate();
        }

        String path = req.getContextPath().isEmpty() ? "/" : req.getContextPath();

        // limpiar cookies que usamos
        Cookie c1 = new Cookie("last_login", "");
        c1.setMaxAge(0); c1.setPath(path); resp.addCookie(c1);

        resp.sendRedirect(req.getContextPath() + "/login");
    }
}

