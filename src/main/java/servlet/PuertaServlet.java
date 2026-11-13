package servlet;

import java.io.IOException;
import java.util.LinkedList;

import controller.ControllerPuerta;
import entities.Puerta;
import util.AppLogger;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/puerta")
public class PuertaServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;

	public PuertaServlet() {
		super();
	}

	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		ControllerPuerta cp = new ControllerPuerta();

		String newParam = request.getParameter("new");
		if (newParam != null) {
			request.getRequestDispatcher("/puerta/form.jsp").forward(request, response);
			return;
		}
		Integer id = ParseId(request, response);
		if (id == null) { return; }

		if (id == 0) {
			LinkedList<Puerta> puertas = cp.GetAll();
			request.setAttribute("puertas", puertas);
			request.getRequestDispatcher("/puerta/list.jsp").forward(request, response);
			return;
		}

		Puerta p = cp.GetOne(id);
		if (p.getId() == 0) {
			request.setAttribute("error", "Puerta not found [id=" + id + "]");
			LinkedList<Puerta> puertas = cp.GetAll();
			request.setAttribute("puertas", puertas);
			request.getRequestDispatcher("/puerta/list.jsp").forward(request, response);
			return;
		}
		request.setAttribute("puerta", p);
		request.getRequestDispatcher("/puerta/form.jsp").forward(request, response);
	}

	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		ControllerPuerta cp = new ControllerPuerta();

		InitResponse(response);

		String numero = request.getParameter("numero");
		if (numero == null || numero.isEmpty()) {
			response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
			response.getWriter().println("Parameter 'numero' is required");
			return;
		}

		Puerta p = new Puerta();
		p.setNumero(numero);
		cp.Add(p);

		AppLogger.info(PuertaServlet.class, "Puerta creada: id=" + p.getId() + ", numero=" + p.getNumero());
		response.sendRedirect(request.getContextPath() + "/puerta");
	}

	protected void doPut(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		ControllerPuerta cp = new ControllerPuerta();

		InitResponse(response);

		Integer id = ParseIdText(request, response);
		if (id == null) { return; }
		if (id == 0) {
			response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
			response.getWriter().println("Parameter 'id' is required");
			return;
		}

		java.util.Map<String, String[]> body = util.ServletUtil.parseBody(request);
		String numero = util.ServletUtil.getParam(body, "numero");
		if (numero == null || numero.isEmpty()) {
			response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
			response.getWriter().println("Parameter 'numero' is required");
			return;
		}

		Puerta p = cp.GetOne(id);
		if (p.getId() == 0) {
			response.setStatus(HttpServletResponse.SC_NOT_FOUND);
			response.getWriter().println("Puerta not found [id=" + id + "]");
			return;
		}

		p.setNumero(numero);
		cp.Update(p);

		AppLogger.info(PuertaServlet.class, "Puerta modificada: id=" + p.getId() + ", numero=" + p.getNumero());
		response.sendRedirect(request.getContextPath() + "/puerta");
	}

	protected void doDelete(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		ControllerPuerta cp = new ControllerPuerta();

		InitResponse(response);

		Integer id = ParseIdText(request, response);
		if (id == null) { return; }
		if (id == 0) {
			response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
			response.getWriter().println("Parameter 'id' is required");
			return;
		}

		Puerta p = cp.GetOne(id);
		if (p.getId() == 0) {
			response.setStatus(HttpServletResponse.SC_NOT_FOUND);
			response.getWriter().println("Puerta not found [id=" + id + "]");
			return;
		}

		if (!cp.Delete(id)) {
			response.setStatus(HttpServletResponse.SC_CONFLICT);
			response.getWriter().println("No se puede eliminar la puerta porque tiene un nino asignado.");
			return;
		}

		AppLogger.info(PuertaServlet.class, "Puerta eliminada: id=" + id + ", numero=" + p.getNumero());
		response.sendRedirect(request.getContextPath() + "/puerta");
	}

	private void InitResponse(HttpServletResponse response) {
		response.setContentType("text/plain");
		response.setCharacterEncoding("UTF-8");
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
			ControllerPuerta cp = new ControllerPuerta();
			LinkedList<Puerta> puertas = cp.GetAll();
			request.setAttribute("puertas", puertas);
			request.getRequestDispatcher("/puerta/list.jsp").forward(request, response);
			return null;
		}
	}
}
