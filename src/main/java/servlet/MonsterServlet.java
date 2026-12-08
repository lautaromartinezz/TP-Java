package servlet;

import java.io.IOException;
import java.util.LinkedList;
import java.util.Set;

import controller.ControllerMonster;
import controller.ControllerRol;
import controller.ControllerUsuario;
import dto.MonsterRankingDTO;
import entities.Monster;
import entities.Usuario;
import util.AppLogger;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/monster")
public class MonsterServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;
	private static final Set<String> SORT_OPTIONS = Set.of(
		"energia_desc", "energia_asc",
		"sustos_desc", "sustos_asc",
		"promedio_desc", "promedio_asc",
		"nombre_asc", "nombre_desc",
		"legajo_asc", "legajo_desc"
	);

	public MonsterServlet() {
		super();
	}

	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		ControllerMonster cm = new ControllerMonster();
		controller.ControllerMiedo cMiedo = new controller.ControllerMiedo();

		String rankingParam = request.getParameter("ranking");
		if (rankingParam != null) {
			String sort = request.getParameter("sort");
			if (sort == null || !SORT_OPTIONS.contains(sort)) {
				sort = "energia_desc";
			}
			String desdeParam = request.getParameter("desde");
			String hastaParam = request.getParameter("hasta");
			java.sql.Date desde = ParseDate(desdeParam);
			java.sql.Date hasta = ParseDate(hastaParam);

			LinkedList<MonsterRankingDTO> ranking = cm.GetRanking(sort, desde, hasta);
			int maxEnergia = 0;
			for (MonsterRankingDTO m : ranking) {
				if (m.getEnergiaTotal() > maxEnergia) {
					maxEnergia = m.getEnergiaTotal();
				}
			}

			request.setAttribute("monsters", ranking);
			request.setAttribute("sort", sort);
			request.setAttribute("desde", desde != null ? desde.toString() : "");
			request.setAttribute("hasta", hasta != null ? hasta.toString() : "");
			request.setAttribute("maxEnergia", maxEnergia);
			request.getRequestDispatcher("/monster/ranking.jsp").forward(request, response);
			return;
		}
		String newParam = request.getParameter("new");
		if (newParam != null) {
			String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
			StringBuilder pass = new StringBuilder(8);
			java.util.Random rnd = new java.util.Random();
			for (int i = 0; i < 8; i++) {
				pass.append(chars.charAt(rnd.nextInt(chars.length())));
			}
			request.setAttribute("generatedPassword", pass.toString());
			request.setAttribute("listaMiedos", cMiedo.GetAll());
			request.setAttribute("roles", new ControllerRol().GetAll());
			request.getRequestDispatcher("/monster/form.jsp").forward(request, response);
			return;
		}
		Integer id = ParseId(request, response);
		if (id == null) { return; }

		if (id == 0) {
			LinkedList<Monster> monsters = cm.GetAll();
			request.setAttribute("monsters", monsters);
			request.getRequestDispatcher("/monster/list.jsp").forward(request, response);
			return;
		}
		Monster m = cm.GetOne(id);
		if (m.getId() == 0) {
			request.setAttribute("error", "Monster not found [id=" + id + "]");
			LinkedList<Monster> monsters = cm.GetAll();
			request.setAttribute("monsters", monsters);
			request.getRequestDispatcher("/monster/list.jsp").forward(request, response);
			return;
		}
		Usuario usuario = new ControllerUsuario().GetByMonster(id);
		request.setAttribute("monster", m);
		request.setAttribute("usuario", usuario);
		request.setAttribute("listaMiedos", cMiedo.GetAll());
		request.setAttribute("roles", new ControllerRol().GetAll());
		request.setAttribute("miedosAsignados", cm.getMiedosAsignados(id));

		request.getRequestDispatcher("/monster/form.jsp").forward(request, response);
	}

	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		ControllerMonster cm = new ControllerMonster();
		InitResponse(response);

		String name = request.getParameter("nombre");
		String password = request.getParameter("password");
		String rol = request.getParameter("rol");

		if (name == null || name.isEmpty() || password == null || password.isEmpty() || rol == null || rol.isEmpty()) {
			response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
			response.getWriter().println("Faltan campos obligatorios");
			return;
		}

		Monster m = new Monster();
		m.setNombre(name);

		cm.Add(m, rol.toLowerCase(), password);

		String[] miedosSeleccionados = request.getParameterValues("miedos");
		if (miedosSeleccionados == null) {
			miedosSeleccionados = new String[0];
		}
		cm.actualizarMiedos(m.getId(), miedosSeleccionados);

		AppLogger.info(MonsterServlet.class, "Empleado creado: id=" + m.getId() + ", nombre=" + m.getNombre() + ", legajo=" + m.getLegajo() + ", rol=" + rol);
		response.sendRedirect(request.getContextPath() + "/monster");
	}

	protected void doPut(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		ControllerMonster cm = new ControllerMonster();
		InitResponse(response);
		java.util.Map<String, String[]> body = util.ServletUtil.parseBody(request);

		Integer id = ParseIdText(request, response);
		if (id == null) { return; }
		if (id == 0) {
			response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
			response.getWriter().println("Parameter 'id' is required");
			return;
		}
		
		String name = util.ServletUtil.getParam(body, "nombre");
		String password = util.ServletUtil.getParam(body, "password");
		String rol = util.ServletUtil.getParam(body, "rol");

		if (name == null || name.isEmpty() || password == null || password.isEmpty() || rol == null || rol.isEmpty()) {
			response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
			response.getWriter().println("Faltan campos obligatorios");
			return;
		}

		Monster m = cm.GetOne(id);
		if (m.getId() == 0) {
			response.setStatus(HttpServletResponse.SC_NOT_FOUND);
			response.getWriter().println("Monster not found [id=" + id + "]");
			return;
		}
		m.setNombre(name);
		cm.Update(m, rol.toLowerCase(), password);

		String[] miedosSeleccionados = util.ServletUtil.getParamValues(body, "miedos");
		if (miedosSeleccionados == null) {
			miedosSeleccionados = new String[0];
		}
		cm.actualizarMiedos(m.getId(), miedosSeleccionados);

		AppLogger.info(MonsterServlet.class, "Empleado modificado: id=" + m.getId() + ", nombre=" + m.getNombre() + ", rol=" + rol);
		response.sendRedirect(request.getContextPath() + "/monster");
	}

	protected void doDelete(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		ControllerMonster cm = new ControllerMonster();

		InitResponse(response);

		Integer id = ParseIdText(request, response);
		if (id == null) { return; }
		if (id == 0) {
			response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
			response.getWriter().println("Parameter 'id' is required");
			return;
		}

		Monster m = cm.GetOne(id);
		if (m.getId() == 0) {
			response.setStatus(HttpServletResponse.SC_NOT_FOUND);
			response.getWriter().println("Monster not found [id=" + id + "]");
			return;
		}

		cm.Delete(id);

		AppLogger.info(MonsterServlet.class, "Empleado eliminado: id=" + id + ", nombre=" + m.getNombre());
		response.sendRedirect(request.getContextPath() + "/monster");
	}

	private void InitResponse(HttpServletResponse response) {
		response.setContentType("text/plain");
		response.setCharacterEncoding("UTF-8");
	}

	private java.sql.Date ParseDate(String value) {
		if (value == null || value.trim().isEmpty()) {
			return null;
		}
		try {
			return java.sql.Date.valueOf(value.trim());
		} catch (IllegalArgumentException e) {
			AppLogger.warn(MonsterServlet.class, "Fecha de ranking invalida: " + value);
			return null;
		}
	}

	private Integer ParseIdText(HttpServletRequest request, HttpServletResponse response) throws IOException {
		String idParam = request.getParameter("id");
		if (idParam == null || idParam.isEmpty()) {
			return 0;
		}
		try {
			return Integer.parseInt(idParam);
		} catch (NumberFormatException e) {
			response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
			response.getWriter().println("Invalid id: " + idParam);
			return null;
		}
	}

	private Integer ParseId(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		String idParam = request.getParameter("id");
		if (idParam == null || idParam.isEmpty()) {
			return 0;
		}
		try {
			return Integer.parseInt(idParam);
		} catch (NumberFormatException e) {
			request.setAttribute("error", "Invalid id: " + idParam);
			ControllerMonster cm = new ControllerMonster();
			LinkedList<Monster> monsters = cm.GetAll();
			request.setAttribute("monsters", monsters);
			request.getRequestDispatcher("/monster/list.jsp").forward(request, response);
			return null;
		}
	}
}
