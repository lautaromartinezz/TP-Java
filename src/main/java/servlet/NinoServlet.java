package servlet;

import java.io.IOException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.LinkedList;

import controller.ControllerMiedo;
import controller.ControllerNino;
import entities.Nino;
import entities.Puerta;
import util.AppLogger;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/nino")
public class NinoServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;

	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		ControllerNino cn = new ControllerNino();

		String newParam = request.getParameter("new");
		if (newParam != null) {
			LoadCombos(request, null);
			request.getRequestDispatcher("/nino/form.jsp").forward(request, response);
			return;
		}

		Integer id = ParseId(request, response);
		if (id == null) { return; }

		if (id == 0) {
			LinkedList<Nino> ninos = cn.GetAll();
			request.setAttribute("ninos", ninos);
			request.getRequestDispatcher("/nino/list.jsp").forward(request, response);
			return;
		}

		Nino n = cn.GetOne(id);
		if (n.getId() == 0) {
			request.setAttribute("error", "Nino not found [id=" + id + "]");
			LinkedList<Nino> ninos = cn.GetAll();
			request.setAttribute("ninos", ninos);
			request.getRequestDispatcher("/nino/list.jsp").forward(request, response);
			return;
		}
		request.setAttribute("nino", n);
		LoadCombos(request, n);
		request.getRequestDispatcher("/nino/form.jsp").forward(request, response);
	}

	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		ControllerNino cn = new ControllerNino();
		InitResponse(response);

		Nino n = new Nino();
		if (!Fill(request, response, n)) { return; }

		if (!cn.PuertaDisponible(n.getPuerta().getId(), 0)) {
			response.setStatus(HttpServletResponse.SC_CONFLICT);
			response.getWriter().println("Esa puerta ya tiene un nino asignado.");
			return;
		}

		cn.Add(n);

		String[] miedosSeleccionados = request.getParameterValues("miedos");
		cn.actualizarMiedos(n.getId(), miedosSeleccionados);

		AppLogger.info(NinoServlet.class, "Nino creado: id=" + n.getId() + ", nombre=" + n.getNombre());
		response.sendRedirect(request.getContextPath() + "/nino");
	}

	protected void doPut(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		ControllerNino cn = new ControllerNino();
		InitResponse(response);
		java.util.Map<String, String[]> body = util.ServletUtil.parseBody(request);

		Integer id = ParseIdText(request, response);
		if (id == null) { return; }
		if (id == 0) {
			response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
			response.getWriter().println("Parameter 'id' is required");
			return;
		}

		Nino n = cn.GetOne(id);
		if (n.getId() == 0) {
			response.setStatus(HttpServletResponse.SC_NOT_FOUND);
			response.getWriter().println("Nino not found [id=" + id + "]");
			return;
		}

		
		if (!Fill(body, response, n)) { return; }

		if (!cn.PuertaDisponible(n.getPuerta().getId(), id)) {
			response.setStatus(HttpServletResponse.SC_CONFLICT);
			response.getWriter().println("Esa puerta ya tiene un nino asignado.");
			return;
		}

		cn.Update(n);

		String[] miedosSeleccionados = util.ServletUtil.getParamValues(body, "miedos");
		cn.actualizarMiedos(n.getId(), miedosSeleccionados);

		AppLogger.info(NinoServlet.class, "Nino modificado: id=" + n.getId() + ", nombre=" + n.getNombre());
		response.sendRedirect(request.getContextPath() + "/nino");
	}

	protected void doDelete(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		ControllerNino cn = new ControllerNino();
		InitResponse(response);

		Integer id = ParseIdText(request, response);
		if (id == null) { return; }
		if (id == 0) {
			response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
			response.getWriter().println("Parameter 'id' is required");
			return;
		}

		Nino n = cn.GetOne(id);
		if (n.getId() == 0) {
			response.setStatus(HttpServletResponse.SC_NOT_FOUND);
			response.getWriter().println("Nino not found [id=" + id + "]");
			return;
		}

		cn.Delete(id);

		AppLogger.info(NinoServlet.class, "Nino eliminado: id=" + id + ", nombre=" + n.getNombre());
		response.sendRedirect(request.getContextPath() + "/nino");
	}

	private boolean Fill(HttpServletRequest request, HttpServletResponse response, Nino n) throws IOException {
		String nombre = request.getParameter("nombre");
		if (nombre == null || nombre.trim().isEmpty()) { BadRequest(response, "Parameter 'nombre' is required"); return false; }
		Date fecha = ParseFecha(request.getParameter("fecha_nacimiento"));
		if (fecha == null) { BadRequest(response, "Parameter 'fecha_nacimiento' is required (format yyyy-MM-dd)"); return false; }
		Integer idPuerta = ParsePositiveInt(request.getParameter("id_puerta"));
		if (idPuerta == null) { BadRequest(response, "Parameter 'id_puerta' is required"); return false; }

		Puerta p = new Puerta();
		p.setId(idPuerta);
		n.setNombre(nombre.trim());
		n.setFechaNacimiento(fecha);
		n.setPuerta(p);
		return true;
	}

	private boolean Fill(java.util.Map<String, String[]> body, HttpServletResponse response, Nino n) throws IOException {
		String nombre = util.ServletUtil.getParam(body, "nombre");
		if (nombre == null || nombre.trim().isEmpty()) { BadRequest(response, "Parameter 'nombre' is required"); return false; }
		Date fecha = ParseFecha(util.ServletUtil.getParam(body, "fecha_nacimiento"));
		if (fecha == null) { BadRequest(response, "Parameter 'fecha_nacimiento' is required (format yyyy-MM-dd)"); return false; }
		Integer idPuerta = ParsePositiveInt(util.ServletUtil.getParam(body, "id_puerta"));
		if (idPuerta == null) { BadRequest(response, "Parameter 'id_puerta' is required"); return false; }

		Puerta p = new Puerta();
		p.setId(idPuerta);
		n.setNombre(nombre.trim());
		n.setFechaNacimiento(fecha);
		n.setPuerta(p);
		return true;
	}

	private void LoadCombos(HttpServletRequest request, Nino ninoActual) {
		ControllerNino cn = new ControllerNino();
		controller.ControllerMiedo cMiedo = new ControllerMiedo();

		LinkedList<Puerta> opciones = new LinkedList<>(cn.GetPuertasLibres());
		if (ninoActual != null && ninoActual.getPuerta() != null) {
			int idActual = ninoActual.getPuerta().getId();
			boolean presente = false;
			for (Puerta p : opciones) {
				if (p.getId() == idActual) { presente = true; break; }
			}
			if (!presente) {
				opciones.add(ninoActual.getPuerta());
			}
			request.setAttribute("miedosAsignados", cn.getMiedosAsignados(ninoActual.getId()));
		}
		request.setAttribute("puertasLibres", opciones);
		request.setAttribute("listaMiedos", cMiedo.GetAll());
	}

	private Date ParseFecha(String value) {
		if (value == null || value.isEmpty()) { return null; }
		try {
			return new SimpleDateFormat("yyyy-MM-dd").parse(value);
		} catch (ParseException e) {
			return null;
		}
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

	private void BadRequest(HttpServletResponse response, String message) throws IOException {
		response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
		response.getWriter().println(message);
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
			ControllerNino cn = new ControllerNino();
			LinkedList<Nino> ninos = cn.GetAll();
			request.setAttribute("ninos", ninos);
			request.getRequestDispatcher("/nino/list.jsp").forward(request, response);
			return null;
		}
	}
}
