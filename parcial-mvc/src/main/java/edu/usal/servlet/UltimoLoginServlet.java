package edu.usal.servlet;

import javax.servlet.http.*;
import javax.servlet.ServletException;
import java.io.IOException;
import java.io.PrintWriter;

// Servlet que muestra al usuario su último inicio de sesión
// Usa una cookie llamada "last_login" para recordar la fecha/hora del último login
public class UltimoLoginServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        // Variable donde se guardara el valor de la cookie
        String lastLogin = null;
        // Obtiene todas las cookies enviadas por el navegador
        Cookie[] cookies = req.getCookies();
        // Si existen cookies, busca la que se llama "last_login"
        if (cookies != null) {
            for (Cookie c : cookies) {
                if ("last_login".equals(c.getName())) {
                    lastLogin = c.getValue(); // guarda el valor (fecha/hora)
                    break;
                }
            }
        }

        // Prepara y escribe directamente el HTML en la respuesta
        resp.setContentType("text/html;charset=UTF-8");
        try (PrintWriter out = resp.getWriter()) {
            out.println("<!DOCTYPE html><html><head><title>Último login</title></head><body>");
            out.println("<h1>Último login</h1>");
            // Si no se encontro la cookie, muestra un mensaje por defecto
            if (lastLogin == null || lastLogin.isBlank()) {
                out.println("<p>No tenemos registro de tu último inicio de sesión.</p>");
            } else {
                // Si existe la cookie, muestra la fecha guardada
                out.println("<p>Tu último inicio de sesión fue: <strong>" + lastLogin + "</strong></p>");
            }
            // Agrega un link para volver a la pantalla de login
            out.println("<p><a href='" + req.getContextPath() + "/login'>Volver al login</a></p>");
            out.println("</body></html>");
        }
    }
}
