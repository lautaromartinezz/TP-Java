<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="java.text.SimpleDateFormat" %>
<%@ page import="java.util.Date" %>
<%@ page import="java.util.LinkedList" %>
<%@ page import="entities.Nino" %>
<%@ page import="entities.Miedo" %>
<%@ page import="entities.PuestoAsignado" %>
<%@ page import="entities.PuertaAsignada" %>
<%@ page import="entities.Resultado" %>
<%@ page import="util.HtmlUtil" %>
<%
	Resultado resultado = (Resultado) request.getAttribute("resultado");
	boolean edit = resultado != null && resultado.getId() > 0;
	boolean asustar = Boolean.TRUE.equals(request.getAttribute("asustar")) && !edit;
	String ctx = request.getContextPath();

	String fechaValor;
	if (edit) {
		fechaValor = resultado.getFechaInput();
	} else {
		fechaValor = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm").format(new Date());
	}
	int idPuertaAsignadaActual = edit && resultado.getPuertaAsignada() != null ? resultado.getPuertaAsignada().getId() : 0;
	int energiaActual = edit ? resultado.getEnergiaGenerada() : 0;

	LinkedList<PuertaAsignada> puertasAsignadas = (LinkedList<PuertaAsignada>) request.getAttribute("puertasAsignadas");

	String titulo;
	if (edit) { titulo = "Editar resultado #" + resultado.getId(); }
	else if (asustar) { titulo = "Asustar a un niño"; }
	else { titulo = "Nuevo resultado"; }
%>
<jsp:include page="/WEB-INF/includes/header.jsp" />

<div class="page-header">
	<h1 class="page-title"><%= titulo %></h1>
</div>

<div class="card card-form">
	<form id="form" class="form" method="post" action="<%= ctx %>/resultado">
		<div class="form-group">
			<label class="form-label" for="fecha">Fecha y hora</label>
			<input class="form-input" type="datetime-local" id="fecha" name="fecha" value="<%= fechaValor %>" required>
		</div>
		<div class="form-group">
			<label class="form-label" for="id_puerta_asignada">Puerta asignada (monstruo - puesto - puerta - niño - fecha)</label>
			<select class="form-select" id="id_puerta_asignada" name="id_puerta_asignada" required onchange="mostrarNino()">
				<option value="">-- Seleccione --</option>
				<%
					if (puertasAsignadas != null) {
						for (PuertaAsignada da : puertasAsignadas) {
							String etiqueta = "";
							PuestoAsignado pa = da.getPuestoAsignado();
							if (pa != null) {
								if (pa.getMonster() != null) { etiqueta += pa.getMonster().getNombre(); }
								if (pa.getPuesto() != null) { etiqueta += " - " + pa.getPuesto().getNombre(); }
							}
							if (da.getPuerta() != null) {
								etiqueta += " - " + da.getPuerta().getNumero();
								if (da.getPuerta().getNino() != null) {
									etiqueta += " (" + da.getPuerta().getNino().getNombre() + ")";
								}
							}
							if (pa != null) { etiqueta += " - " + pa.getFechaFormateada(); }
				%>
				<option value="<%= da.getId() %>" <%= (da.getId() == idPuertaAsignadaActual ? "selected" : "") %>><%= HtmlUtil.escapeHtml(etiqueta) %></option>
				<%
						}
					}
				%>
			</select>
		</div>
		<div id="info-nino" class="alert" style="background: rgba(99,102,241,0.12); border: 1px solid var(--color-accent); color: var(--color-text);">
			Seleccione una puerta para ver el niño y sus miedos.
		</div>
		<div class="form-group">
			<label class="form-label" for="energia_generada">Energía generada (0 a 1000)</label>
			<input class="form-input" type="number" id="energia_generada" name="energia_generada" min="0" max="1000" value="<%= energiaActual %>" required>
		</div>
		<div class="alert alert-error" id="error" hidden></div>
		<div class="form-actions">
			<button type="submit" class="btn btn-primary">
				<i data-lucide="<%= asustar ? "ghost" : "save" %>" class="icon-sm"></i>
				<%= edit ? "Guardar" : (asustar ? "Asustar" : "Crear") %>
			</button>
			<a href="<%= ctx %>/resultado" class="btn btn-ghost">Volver</a>
		</div>
	</form>
</div>

<script>
	var ctx = '<%= ctx %>';
	var edit = <%= edit %>;
	var id = <%= edit ? resultado.getId() : 0 %>;
	var puertasInfo = {};
	<%
		if (puertasAsignadas != null) {
			for (PuertaAsignada da : puertasAsignadas) {
				Nino n = da.getPuerta() != null ? da.getPuerta().getNino() : null;
				String ninoNombre = n != null ? HtmlUtil.escapeJs(n.getNombre()) : "";
				StringBuilder miedos = new StringBuilder();
				if (n != null && n.getMiedos() != null) {
					for (Miedo mie : n.getMiedos()) {
						if (miedos.length() > 0) { miedos.append(" | "); }
						miedos.append(HtmlUtil.escapeJs(mie.getNombre()));
					}
				}
	%>
	puertasInfo['<%= da.getId() %>'] = { nino: '<%= ninoNombre %>', miedos: '<%= miedos.toString() %>' };
	<%
			}
		}
	%>

	function mostrarNino() {
		var idSel = document.getElementById('id_puerta_asignada').value;
		var box = document.getElementById('info-nino');
		var info = puertasInfo[idSel];
		if (!info) {
			box.textContent = 'Seleccione una puerta para ver el niño y sus miedos.';
			return;
		}
		box.innerHTML = '<strong>Niño:</strong> ' + (info.nino || 'Sin niño asignado')
			+ '<br><strong>Miedos:</strong> ' + (info.miedos || 'Sin miedos cargados');
	}

	document.getElementById('form').addEventListener('submit', function(e) {
		e.preventDefault();
		var fecha = document.getElementById('fecha').value;
		var idPuertaAsignada = document.getElementById('id_puerta_asignada').value;
		var energia = document.getElementById('energia_generada').value;
		if (!idPuertaAsignada) {
			var error = document.getElementById('error');
			error.textContent = 'Seleccione una puerta asignada';
			error.hidden = false;
			return;
		}
		if (energia === '' || Number(energia) < 0 || Number(energia) > 1000) {
			var error2 = document.getElementById('error');
			error2.textContent = 'La energía debe estar entre 0 y 1000';
			error2.hidden = false;
			return;
		}
		var body = 'fecha=' + encodeURIComponent(fecha)
			+ '&id_puerta_asignada=' + encodeURIComponent(idPuertaAsignada)
			+ '&energia_generada=' + encodeURIComponent(energia);
		var url = ctx + '/resultado';
		if (edit) {
			url += '?id=' + id;
		}
		fetch(url, {
			method: edit ? 'PUT' : 'POST',
			headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
			body: body
		}).then(function(res) {
			if (res.ok || res.redirected) {
				location.href = ctx + '/resultado';
			} else {
				return res.text().then(function(msg) {
					var error = document.getElementById('error');
					error.textContent = msg;
					error.hidden = false;
				});
			}
		});
	});

	document.addEventListener('DOMContentLoaded', mostrarNino);
</script>

<jsp:include page="/WEB-INF/includes/footer.jsp" />
