package servlet;

import java.io.IOException;
import java.time.LocalDate;
import java.util.LinkedList;
import controller.*;
import entities.Monster;
import util.AppLogger;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/dashboard")
public class DashboardServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String rol = (String) request.getAttribute("rolUsuario");
        if (rol == null) {
            response.sendRedirect(request.getContextPath() + "/login.jsp");
            return;
        }

        rol = rol.toLowerCase();
        AppLogger.info(DashboardServlet.class, "Acceso al dashboard con rol=" + rol);

        java.sql.Date hoy = java.sql.Date.valueOf(LocalDate.now());
        request.setAttribute("fechaHoy", hoy);

        // 2. Enrutar según el rol
        if (rol.equals("admin")) {
            int totalPuestos = new ControllerPuesto().GetAll().size();
            int puestosAsignadosHoy = new ControllerPuestoAsignado().contarAsignacionesHoy(hoy);

            request.setAttribute("totalMonstruos", new ControllerMonster().GetAll().size());
            request.setAttribute("totalPuertas", new ControllerPuerta().GetAll().size());
            request.setAttribute("totalPuestos", totalPuestos);
            request.setAttribute("totalPuestosAsignados", new ControllerPuestoAsignado().GetAll().size());
            request.setAttribute("totalPuertasAsignadas", new ControllerPuertaAsignada().GetAll().size());
            request.setAttribute("totalResultados", new ControllerResultado().GetAll().size());

            request.setAttribute("puertasLibres", new ControllerPuerta().contarPuertasLibres());
            request.setAttribute("puertasAsignadasHoy", new ControllerPuertaAsignada().contarPuertasAsignadasHoy(hoy));
            request.setAttribute("energiaHoy", new ControllerResultado().sumarEnergiaHoy(hoy));
            request.setAttribute("puestosAsignadosHoy", puestosAsignadosHoy);
            request.setAttribute("puestosVacios", Math.max(0, totalPuestos - puestosAsignadosHoy));

            LinkedList<Monster> ranking = new ControllerMonster().GetRanking();
            if (ranking.size() > 3) {
                ranking = new LinkedList<>(ranking.subList(0, 3));
            }
            request.setAttribute("topMonstruos", ranking);

            java.sql.Date desde = java.sql.Date.valueOf(LocalDate.now().minusDays(6));
            request.setAttribute("energiaPorDia", new ControllerResultado().getEnergiaPorDia(desde, hoy));

            request.getRequestDispatcher("/WEB-INF/dashboard-admin.jsp").forward(request, response);

        } else if (rol.equals("operario")) {
            int totalPuestos = new ControllerPuesto().GetAll().size();
            int puestosAsignadosHoy = new ControllerPuestoAsignado().contarAsignacionesHoy(hoy);

            request.setAttribute("totalPuestos", totalPuestos);
            request.setAttribute("totalPuestosAsignados", new ControllerPuestoAsignado().GetAll().size());
            request.setAttribute("totalPuertasAsignadas", new ControllerPuertaAsignada().GetAll().size());
            request.setAttribute("puestosAsignadosHoy", puestosAsignadosHoy);
            request.setAttribute("puestosVacios", Math.max(0, totalPuestos - puestosAsignadosHoy));
            request.setAttribute("puertasAsignadasHoy", new ControllerPuertaAsignada().contarPuertasAsignadasHoy(hoy));
            request.setAttribute("monstruosAsignadosHoy", new ControllerPuestoAsignado().contarMonstruosAsignadosHoy(hoy));
            request.setAttribute("ultimasAsignaciones", new ControllerPuertaAsignada().getUltimasAsignadasHoy(hoy, 5));
            request.setAttribute("asignacionesDeHoy", new ControllerPuestoAsignado().getAsignacionesHoy(hoy, 10));

            request.getRequestDispatcher("/WEB-INF/dashboard-operario.jsp").forward(request, response);

        } else if (rol.equals("monstruo")) {
            Integer idMonstruo = (Integer) request.getAttribute("idMonstruo");
            request.setAttribute("ultimosSustos", new ControllerResultado().getTop3Historial(idMonstruo));
            request.setAttribute("historialSustos", new ControllerResultado().getHistorialSustos(idMonstruo));
            ControllerResultado cr = new ControllerResultado();
            request.setAttribute("promedioMonstruo", cr.promedioEnergia(idMonstruo));
            request.setAttribute("promedioPlanta", cr.promedioEnergiaPlanta());
            request.setAttribute("puertasHoy", new ControllerPuertaAsignada().contarPuertasPendientes(idMonstruo));
            request.setAttribute("energiaTotal", new ControllerResultado().sumarEnergiaTotal(idMonstruo));

            java.util.List<dto.AsignacionMonstruoDTO> pendientes =
                    new ControllerPuertaAsignada().getTop3Pendientes(idMonstruo);
            ControllerPuerta cp = new ControllerPuerta();
            for (dto.AsignacionMonstruoDTO pendiente : pendientes) {
                pendiente.setCompatible(cp.esCompatible(idMonstruo, pendiente.getIdPuerta()));
            }
            request.setAttribute("listaPuertasPendientes", pendientes);

            request.getRequestDispatcher("/WEB-INF/dashboard-monstruo.jsp").forward(request, response);
        } else {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Rol no autorizado.");
        }
    }
}