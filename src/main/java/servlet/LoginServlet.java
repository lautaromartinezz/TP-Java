package servlet;

import controller.ControllerUsuario;
import entities.Usuario;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import util.AppLogger;
import java.io.IOException;
import java.security.Key;
import java.util.Date;

@WebServlet("/Login")
public class LoginServlet extends HttpServlet {
    public static final Key SECRET_KEY = Keys.hmacShaKeyFor("MonstersIncSecretKeyParaJWT2024SuperSegura!!".getBytes());

    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        int legajo = 0;
        try {
            legajo = Integer.parseInt(request.getParameter("legajo"));
        } catch (NumberFormatException e) {
            AppLogger.warn(LoginServlet.class, "Intento de login con legajo inválido: " + request.getParameter("legajo"));
            response.sendRedirect("login.jsp?error=formato_invalido");
            return;
        }
        String password = request.getParameter("password");
        ControllerUsuario cu = new ControllerUsuario();
        Usuario usuario = cu.login(legajo, password);

        if (usuario != null) {
            String jwt = Jwts.builder()
                    .setSubject(usuario.getMonsterNombre())
                    .claim("idMonstruo", usuario.getIdMonster())
                    .claim("rol", usuario.getRolNombre())
                    .setIssuedAt(new Date())
                    .setExpiration(new Date(System.currentTimeMillis() + 3600000))
                    .signWith(SECRET_KEY)
                    .compact();

            Cookie cookie = new Cookie("jwt_token", jwt);
            cookie.setHttpOnly(true);
            cookie.setPath("/");
            cookie.setMaxAge(3600);
            response.addCookie(cookie);

            AppLogger.info(LoginServlet.class, "Login exitoso: legajo=" + legajo + ", nombre=" + usuario.getMonsterNombre() + ", rol=" + usuario.getRolNombre());
            response.sendRedirect(request.getContextPath() + "/dashboard");
        } else {
            AppLogger.warn(LoginServlet.class, "Login fallido: legajo=" + legajo);
            response.sendRedirect("login.jsp?error=1");
        }
    }
}
