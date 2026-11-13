package servlet;

import java.io.IOException;
import java.time.LocalDate;

import controller.ControllerPuerta;
import controller.ControllerPuestoAsignado;
import controller.ControllerPuertaAsignada;
import controller.ControllerMonster;
import controller.ControllerPuesto;
import entities.Monster;
import entities.Puerta;
import entities.Puesto;
import entities.PuestoAsignado;
import entities.PuertaAsignada;
import util.AppLogger;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/asignacion")
public class AsignacionServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;

	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		ControllerPuesto cpuesto = new ControllerPuesto();
		ControllerMonster cmonster = new ControllerMonster();
		ControllerPuerta cpuerta = new ControllerPuerta();
		ControllerPuestoAsignado cpa = new ControllerPuestoAsignado();

		String fechaParam = request.getParameter("fecha");
		LocalDate fechaSolicitada = (fechaParam != null && !fechaParam.isEmpty()) ? LocalDate.parse(fechaParam) : LocalDate.now();
		LocalDate hoy = LocalDate.now();

		boolean esEditable = fechaSolicitada.isEqual(hoy);

		request.setAttribute("fechaMostrada", fechaSolicitada.toString());
		request.setAttribute("esEditable", esEditable);

		request.setAttribute("puestos", cpuesto.GetAll());
		request.setAttribute("monstruos", cmonster.GetAll());
		request.setAttribute("puertas", cpuerta.GetAll());

		java.sql.Date sqlFecha = java.sql.Date.valueOf(fechaSolicitada);
		request.setAttribute("monstruosDelDia", cpa.getMonstruosDelDia(sqlFecha));
		request.setAttribute("puertasDelDia", cpa.getPuertasDelDia(sqlFecha));

		request.getRequestDispatcher("/asignacion/planta.jsp").forward(request, response);
	}

	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		boolean ajax = esPeticionAjax(request);
		try {
			ControllerPuestoAsignado cpa = new ControllerPuestoAsignado();
			ControllerPuertaAsignada cda = new ControllerPuertaAsignada();
			ControllerPuerta cpuerta = new ControllerPuerta();

			String[] puestosActivos = request.getParameterValues("puestosActivos");
			String fechaParam = request.getParameter("fecha");
			java.time.LocalDate fechaSolicitada = (fechaParam != null && !fechaParam.isEmpty())
					? java.time.LocalDate.parse(fechaParam)
					: java.time.LocalDate.now();
			java.sql.Date fechaSql = java.sql.Date.valueOf(fechaSolicitada);

			boolean huboIncompatibles = false;

			if (puestosActivos != null) {
				for (String idPuestoStr : puestosActivos) {
					String idMonsterStr = request.getParameter("idMonster_" + idPuestoStr);
					String[] puertasSeleccionadas = request.getParameterValues("puertas_" + idPuestoStr);

					if (idMonsterStr != null && !idMonsterStr.isEmpty()) {
						int idMonster = Integer.parseInt(idMonsterStr);
						PuestoAsignado pa = new PuestoAsignado();
						Puesto p = new Puesto(); p.setId(Integer.parseInt(idPuestoStr));
						Monster m = new Monster(); m.setId(idMonster);

						pa.setPuesto(p);
						pa.setMonster(m);
						pa.setFecha(fechaSql);

						AppLogger.info(AsignacionServlet.class, "Evaluando puesto " + idPuestoStr + " para monstruo " + idMonster);

						int idGuardado = cpa.UpdateMonstruo(pa);

						if (idGuardado > 0) {
							AppLogger.info(AsignacionServlet.class, "El puesto ya existia. Monstruo actualizado. ID: " + idGuardado);
							pa.setId(idGuardado);
						} else {
							if (cpa.AsignacionValida(pa)) {
								AppLogger.info(AsignacionServlet.class, "Nueva asignacion del dia. Creando puesto...");
								cpa.Add(pa);
							} else {
								AppLogger.warn(AsignacionServlet.class, "Asignacion rechazada: el monstruo ya esta en otro puesto hoy.");
								continue;
							}
						}

						if (pa.getId() > 0) {
							cda.DeleteByPuestoAsignado(pa.getId());

							if (puertasSeleccionadas != null && puertasSeleccionadas.length > 0) {
								java.util.HashSet<String> puertasUnicas = new java.util.HashSet<>();
								for (String idp : puertasSeleccionadas) {
									puertasUnicas.add(idp);
								}

								for (String idPuerta : puertasUnicas) {
									int idPuertaInt = Integer.parseInt(idPuerta);
									if (!cpuerta.esCompatible(idMonster, idPuertaInt)) {
										huboIncompatibles = true;
										AppLogger.warn(AsignacionServlet.class, "Puerta " + idPuertaInt + " omitida: el monstruo " + idMonster + " no comparte miedos con el nino.");
										continue;
									}

									PuertaAsignada da = new PuertaAsignada();
									Puerta puerta = new Puerta();
									puerta.setId(idPuertaInt);

									da.setPuestoAsignado(pa);
									da.setPuerta(puerta);

									cda.Add(da);
								}
							} else {
								AppLogger.info(AsignacionServlet.class, "Se guardo el puesto sin puertas asignadas.");
							}
						}
					}
				}
			}

			AppLogger.info(AsignacionServlet.class, "Asignacion diaria guardada correctamente.");

			if (ajax) {
				responderJson(response, HttpServletResponse.SC_OK,
						"{\"ok\":true,\"huboIncompatibles\":" + huboIncompatibles + "}");
				return;
			}

			String target = request.getContextPath() + "/asignacion?success=true";
			if (huboIncompatibles) {
				target += "&compat=false";
			}
			response.sendRedirect(target);
		} catch (Exception e) {
			AppLogger.error(AsignacionServlet.class, "Error al guardar la asignacion diaria", e);
			if (ajax) {
				responderJson(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
						"{\"ok\":false,\"error\":\"" + jsonEscape(mensajeError(e)) + "\"}");
				return;
			}
			throw new ServletException(e);
		}
	}

	private boolean esPeticionAjax(HttpServletRequest request) {
		String accept = request.getHeader("Accept");
		String requestedWith = request.getHeader("X-Requested-With");
		return "XMLHttpRequest".equals(requestedWith)
				|| (accept != null && accept.contains("application/json"));
	}

	private void responderJson(HttpServletResponse response, int estado, String json) throws IOException {
		response.setStatus(estado);
		response.setContentType("application/json");
		response.setCharacterEncoding("UTF-8");
		response.getWriter().write(json);
	}

	private String mensajeError(Exception e) {
		String mensaje = e.getMessage();
		return (mensaje == null || mensaje.trim().isEmpty())
				? "Ocurrio un error inesperado al guardar las asignaciones."
				: mensaje;
	}

	private static String jsonEscape(String texto) {
		if (texto == null) { return ""; }
		StringBuilder sb = new StringBuilder();
		for (int i = 0; i < texto.length(); i++) {
			char c = texto.charAt(i);
			switch (c) {
				case '"': sb.append("\\\""); break;
				case '\\': sb.append("\\\\"); break;
				case '\n': sb.append("\\n"); break;
				case '\r': sb.append("\\r"); break;
				case '\t': sb.append("\\t"); break;
				default:
					if (c < 0x20) {
						sb.append(String.format("\\u%04x", (int) c));
					} else {
						sb.append(c);
					}
			}
		}
		return sb.toString();
	}
}
