package servlet;

import java.io.IOException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.LinkedList;

import controller.ControllerPuertaAsignada;
import controller.ControllerResultado;
import entities.PuertaAsignada;
import entities.Resultado;
import util.AppLogger;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/resultado")
public class ResultadoServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;

	public ResultadoServlet() {
		super();
	}

	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		ControllerResultado cr = new ControllerResultado();
		String rol = (String) request.getAttribute("rolUsuario");

		if ("monstruo".equalsIgnoreCase(rol)) {
			Integer idMonstruo = (Integer) request.getAttribute("idMonstruo");
			ControllerPuertaAsignada cpa = new ControllerPuertaAsignada();
			request.setAttribute("listaAsignaciones", cpa.getAllAsignaciones(idMonstruo));
			request.setAttribute("hoyStr", java.time.LocalDate.now().toString()); // <-- AGREGADO
			request.getRequestDispatcher("/monster/asignaciones-monstruo.jsp").forward(request, response);
			return;
		}

		String newParam = request.getParameter("new");
		if (newParam != null) {
			LoadCombos(request);
			request.getRequestDispatcher("/resultado/form.jsp").forward(request, response);
			return;
		}

		String asustarParam = request.getParameter("asustar");
		if (asustarParam != null) {
			request.setAttribute("asustar", true);
			LoadCombos(request);
			request.getRequestDispatcher("/resultado/form.jsp").forward(request, response);
			return;
		}

		Integer id = ParseId(request, response);
		if (id == null) { return; }

		if (id == 0) {
			LinkedList<Resultado> resultados = cr.GetAll();
			request.setAttribute("resultados", resultados);
			request.getRequestDispatcher("/resultado/list.jsp").forward(request, response);
			return;
		}

		Resultado r = cr.GetOne(id);
		if (r.getId() == 0) {
			request.setAttribute("error", "Resultado not found [id=" + id + "]");
			LinkedList<Resultado> resultados = cr.GetAll();
			request.setAttribute("resultados", resultados);
			request.getRequestDispatcher("/resultado/list.jsp").forward(request, response);
			return;
		}
		request.setAttribute("resultado", r);
		LoadCombos(request);
		request.getRequestDispatcher("/resultado/form.jsp").forward(request, response);
	}

	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		ControllerResultado cr = new ControllerResultado();
		String rol = (String) request.getAttribute("rolUsuario");
		Integer idMonstruo = (Integer) request.getAttribute("idMonstruo");
		InitResponse(response);

		String action = request.getParameter("action");

		if ("insert".equals(action)) {
			try {
				int idPuertaAsignada = Integer.parseInt(request.getParameter("id_puerta_asignada"));
				int energia = Integer.parseInt(request.getParameter("energia_generada"));

				if (energia < 0 || energia > 1000) {
					response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
					response.getWriter().println("La energia debe estar entre 0 y 1000.");
					return;
				}

				if ("monstruo".equals(rol)) {
					ControllerPuertaAsignada cpa = new ControllerPuertaAsignada();
					if (!cpa.perteneceAMonstruo(idPuertaAsignada, idMonstruo)) {
						AppLogger.warn(ResultadoServlet.class, "Intento de registrar susto en puerta ajena: monstruo=" + idMonstruo + ", puertaAsignada=" + idPuertaAsignada);
						response.sendError(HttpServletResponse.SC_FORBIDDEN, "No podes registrar sustos en puertas ajenas.");
						return;
					}
					// <-- AGREGADO: Bloqueo si la asignación no es de hoy
					if (!cpa.esAsignacionDeHoy(idPuertaAsignada)) {
						AppLogger.warn(ResultadoServlet.class, "Intento de registrar susto fuera de fecha: monstruo=" + idMonstruo + ", puertaAsignada=" + idPuertaAsignada);
						response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Solo podes cargar resultados de asignaciones del dia de hoy.");
						return;
					}
				}

				Resultado res = new Resultado();
				PuertaAsignada pa = new PuertaAsignada();
				pa.setId(idPuertaAsignada);

				res.setPuertaAsignada(pa);
				res.setEnergiaGenerada(energia);
				res.setFecha(new Date());

				cr.Add(res);

				AppLogger.info(ResultadoServlet.class, "Susto rapido registrado: puertaAsignada=" + idPuertaAsignada + ", energia=" + energia);
				response.sendRedirect(request.getContextPath() + "/dashboard");
				return;
			} catch (Exception e) {
				AppLogger.error(ResultadoServlet.class, "Error al registrar susto rapido", e);
				response.sendRedirect(request.getContextPath() + "/dashboard?error=1");
				return;
			}
		}

		if (!"admin".equals(rol)) {
			response.sendError(HttpServletResponse.SC_FORBIDDEN, "No tenes permisos para crear resultados de esta forma.");
			return;
		}

		Resultado r = new Resultado();
		if (!Fill(request, response, r)) { return; }
		cr.Add(r);

		AppLogger.info(ResultadoServlet.class, "Resultado creado: puertaAsignada=" + r.getPuertaAsignada().getId() + ", energia=" + r.getEnergiaGenerada());
		response.sendRedirect(request.getContextPath() + "/resultado");
	}

	protected void doPut(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		ControllerResultado cr = new ControllerResultado();

		InitResponse(response);

		Integer id = ParseIdText(request, response);
		if (id == null) { return; }
		if (id == 0) {
			response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
			response.getWriter().println("Parameter 'id' is required");
			return;
		}

		Resultado r = cr.GetOne(id);
		if (r.getId() == 0) {
			response.setStatus(HttpServletResponse.SC_NOT_FOUND);
			response.getWriter().println("Resultado not found [id=" + id + "]");
			return;
		}

		java.util.Map<String, String[]> body = util.ServletUtil.parseBody(request);
		if (!Fill(body, response, r)) { return; }
		cr.Update(r);

		AppLogger.info(ResultadoServlet.class, "Resultado modificado: id=" + r.getId() + ", energia=" + r.getEnergiaGenerada());
		response.sendRedirect(request.getContextPath() + "/resultado");
	}

	protected void doDelete(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		ControllerResultado cr = new ControllerResultado();

		InitResponse(response);

		Integer id = ParseIdText(request, response);
		if (id == null) { return; }
		if (id == 0) {
			response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
			response.getWriter().println("Parameter 'id' is required");
			return;
		}

		Resultado r = cr.GetOne(id);
		if (r.getId() == 0) {
			response.setStatus(HttpServletResponse.SC_NOT_FOUND);
			response.getWriter().println("Resultado not found [id=" + id + "]");
			return;
		}

		cr.Delete(id);

		AppLogger.info(ResultadoServlet.class, "Resultado eliminado: id=" + id);
		response.sendRedirect(request.getContextPath() + "/resultado");
	}

	private boolean Fill(java.util.Map<String, String[]> body, HttpServletResponse response, Resultado r) throws IOException {
		Date fecha = ParseFecha(util.ServletUtil.getParam(body, "fecha"));
		if (fecha == null) { BadRequest(response, "Parameter 'fecha' is required (format yyyy-MM-ddTHH:mm)"); return false; }

		Integer idPuertaAsignada = ParsePositiveInt(util.ServletUtil.getParam(body, "id_puerta_asignada"));
		if (idPuertaAsignada == null) { BadRequest(response, "Parameter 'id_puerta_asignada' is required"); return false; }

		Integer energia = util.ServletUtil.parseInt(util.ServletUtil.getParam(body, "energia_generada"));
		if (energia == null || energia < 0 || energia > 1000) {
			BadRequest(response, "La energia debe estar entre 0 y 1000.");
			return false;
		}

		PuertaAsignada puertaAsignada = new PuertaAsignada();
		puertaAsignada.setId(idPuertaAsignada);

		r.setFecha(fecha);
		r.setPuertaAsignada(puertaAsignada);
		r.setEnergiaGenerada(energia);
		return true;
	}

	private boolean Fill(HttpServletRequest request, HttpServletResponse response, Resultado r) throws IOException {
		Date fecha = ParseFecha(request.getParameter("fecha"));
		if (fecha == null) { BadRequest(response, "Parameter 'fecha' is required (format yyyy-MM-ddTHH:mm)"); return false; }

		Integer idPuertaAsignada = ParsePositiveInt(request.getParameter("id_puerta_asignada"));
		if (idPuertaAsignada == null) { BadRequest(response, "Parameter 'id_puerta_asignada' is required"); return false; }

		Integer energia = util.ServletUtil.parseInt(request.getParameter("energia_generada"));
		if (energia == null || energia < 0 || energia > 1000) {
			BadRequest(response, "La energia debe estar entre 0 y 1000.");
			return false;
		}

		PuertaAsignada puertaAsignada = new PuertaAsignada();
		puertaAsignada.setId(idPuertaAsignada);

		r.setFecha(fecha);
		r.setPuertaAsignada(puertaAsignada);
		r.setEnergiaGenerada(energia);
		return true;
	}

	private void BadRequest(HttpServletResponse response, String message) throws IOException {
		response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
		response.getWriter().println(message);
	}

	private Date ParseFecha(String value) {
		if (value == null || value.isEmpty()) { return null; }
		String[] patterns = { "yyyy-MM-dd'T'HH:mm", "yyyy-MM-dd'T'HH:mm:ss", "yyyy-MM-dd HH:mm:ss" };
		for (String pattern : patterns) {
			try {
				return new SimpleDateFormat(pattern).parse(value);
			} catch (ParseException e) {
				// try next pattern
			}
		}
		return null;
	}

	private Integer ParsePositiveInt(String value) {
		if (value == null || value.isEmpty()) { return null; }
		try {
			int parsed = Integer.parseInt(value);
			return parsed > 0 ? parsed : null;
		} catch (NumberFormatException e) {
			return null;
		}
	}

	private void LoadCombos(HttpServletRequest request) {
		ControllerPuertaAsignada cda = new ControllerPuertaAsignada();
		request.setAttribute("puertasAsignadas", cda.GetAll());
	}

	private void InitResponse(HttpServletResponse response) {
		response.setContentType("text/plain");
		response.setCharacterEncoding("UTF-8");
	}

	private Integer ParseIdText(HttpServletRequest request, HttpServletResponse response) throws IOException {
		String idParam = request.getParameter("id");
		if (idParam == null || idParam.isEmpty()) { return 0; }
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
		if (idParam == null || idParam.isEmpty()) { return 0; }
		try {
			return Integer.parseInt(idParam);
		} catch (NumberFormatException e) {
			request.setAttribute("error", "Invalid id: " + idParam);
			ControllerResultado cr = new ControllerResultado();
			LinkedList<Resultado> resultados = cr.GetAll();
			request.setAttribute("resultados", resultados);
			request.getRequestDispatcher("/resultado/list.jsp").forward(request, response);
			return null;
		}
	}
}