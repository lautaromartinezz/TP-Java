package filter;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import servlet.LoginServlet;
import util.AppLogger;
import java.io.IOException;

@WebFilter("/*")
public class AuthFilter implements Filter {

    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain) throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) res;

        String contextPath = request.getContextPath();
        String fullPath = request.getRequestURI();
        String path = fullPath.startsWith(contextPath) ? fullPath.substring(contextPath.length()) : fullPath;
        String query = request.getQueryString();

        // Rutas publicas: login, logout, index, home y recursos estaticos
        if (path.equals("/login.jsp") || path.equals("/Login") || path.equals("/Logout")
                || path.equals("/index.jsp") || path.equals("/")
                || path.startsWith("/css/") || path.startsWith("/js/") || path.startsWith("/img/")
                || path.startsWith("/favicon")) {
            chain.doFilter(request, response);
            return;
        }

        String token = null;
        if (request.getCookies() != null) {
            for (Cookie cookie : request.getCookies()) {
                if ("jwt_token".equals(cookie.getName())) {
                    token = cookie.getValue();
                }
            }
        }

        if (token == null) {
            response.sendRedirect(contextPath + "/login.jsp");
            return;
        }

        try {
            Claims claims = Jwts.parserBuilder()
                    .setSigningKey(LoginServlet.SECRET_KEY)
                    .build()
                    .parseClaimsJws(token)
                    .getBody();

            String rol = claims.get("rol", String.class);
            if (rol != null) {
                rol = rol.toLowerCase();
            }
            request.setAttribute("usuarioLogueado", claims.getSubject());
            request.setAttribute("rolUsuario", rol);
            request.setAttribute("idMonstruo", claims.get("idMonstruo", Integer.class));

            // ADMIN: acceso total
            if ("admin".equals(rol)) {
                chain.doFilter(request, response);
                return;
            }

            // OPERARIO: asignacion de monstruos a puestos y puertas a puestos
            if ("operario".equals(rol)) {
                if (path.equals("/dashboard")
                        || path.equals("/asignacion")
                        || path.startsWith("/puesto-asignado")
                        || path.startsWith("/puerta-asignada")
                        || (path.equals("/monster") && "GET".equalsIgnoreCase(request.getMethod())
                            && query != null && query.contains("ranking=true"))) {
                    chain.doFilter(request, response);
                    return;
                }
            }

            // MONSTRUO: resultados propios, ranking y dashboard
            if ("monstruo".equals(rol)) {
                if (path.equals("/dashboard")
                        || path.startsWith("/resultado")
                        || (path.equals("/monster") && "GET".equalsIgnoreCase(request.getMethod())
                            && query != null && query.contains("ranking=true"))) {
                    chain.doFilter(request, response);
                    return;
                }
            }

            AppLogger.warn(AuthFilter.class, "Acceso denegado: rol=" + rol + ", ruta=" + path);
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Tu rol de " + rol + " no tiene permisos para esta zona.");

        } catch (Exception e) {
            AppLogger.warn(AuthFilter.class, "Token invalido o expirado en ruta " + path + ": " + e.getMessage());
            Cookie deleteCookie = new Cookie("jwt_token", null);
            deleteCookie.setMaxAge(0);
            deleteCookie.setPath("/");
            response.addCookie(deleteCookie);
            response.sendRedirect(contextPath + "/login.jsp?error=token_invalido");
        }
    }
}
