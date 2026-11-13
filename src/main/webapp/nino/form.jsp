<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="entities.Nino" %>
<%@ page import="entities.Puerta" %>
<%@ page import="util.HtmlUtil" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%
	Nino nino = (Nino) request.getAttribute("nino");
	boolean edit = nino != null && nino.getId() > 0;
	String ctx = request.getContextPath();
	String nombre = edit ? nino.getNombre() : "";
	String fechaNacimiento = edit ? nino.getFechaNacimientoInput() : "";
	int idPuertaActual = edit && nino.getPuerta() != null ? nino.getPuerta().getId() : 0;
%>
<c:set var="idPuertaActual" value="<%= idPuertaActual %>" />
<jsp:include page="/WEB-INF/includes/header.jsp" />

<div class="page-header">
	<h1 class="page-title"><%= edit ? "Editar niño #" + nino.getId() : "Nuevo niño" %></h1>
</div>

<div class="card card-form">
	<form id="form" class="form" method="post" action="<%= ctx %>/nino">
		<div class="form-group">
			<label class="form-label" for="nombre">Nombre</label>
			<input class="form-input" type="text" id="nombre" name="nombre" value="<%= HtmlUtil.escapeHtml(nombre) %>" required>
		</div>
		<div class="form-group">
			<label class="form-label" for="fecha_nacimiento">Fecha de nacimiento</label>
			<input class="form-input" type="date" id="fecha_nacimiento" name="fecha_nacimiento" value="<%= fechaNacimiento %>" required>
			<p class="form-help">La edad se calcula automáticamente. Es importante porque los niños dejan de tener miedo a cierta edad.</p>
		</div>
		<div class="form-group">
			<label class="form-label" for="id_puerta">Puerta asignada</label>
			<select class="form-select" id="id_puerta" name="id_puerta" required>
				<option value="">-- Seleccione una puerta libre --</option>
				<c:forEach var="puerta" items="${puertasLibres}">
					<option value="${puerta.id}" ${puerta.id == idPuertaActual ? 'selected' : ''}>${puerta.numero}</option>
				</c:forEach>
			</select>
			<p class="form-help">Todo niño debe tener una puerta. Las puertas ya ocupadas no aparecen en la lista.</p>
		</div>
		<div class="form-group" style="margin-top: 20px;">
			<p class="form-label" style="margin-bottom: 8px;">Miedos del niño</p>
			<div style="display: grid; grid-template-columns: repeat(auto-fill, minmax(180px, 1fr)); gap: 12px; background: rgba(0,0,0,0.2); padding: 20px; border-radius: 8px; border: 1px solid var(--color-border);">
				<c:forEach var="miedo" items="${listaMiedos}">
					<label style="display: flex; align-items: center; gap: 8px; color: var(--color-text); cursor: pointer; font-size: 0.95rem;">
						<input type="checkbox" name="miedos" value="${miedo.id}"
							   <c:if test="${miedosAsignados != null && miedosAsignados.contains(miedo.id)}">checked</c:if>
							   style="width: 18px; height: 18px; accent-color: var(--color-accent);">
						${miedo.nombre}
					</label>
				</c:forEach>
				<c:if test="${empty listaMiedos}">
					<span style="color: #ff5555; font-size: 0.9rem;">No hay miedos creados en el sistema.</span>
				</c:if>
			</div>
		</div>

		<div class="alert alert-error" id="error" hidden></div>

		<div class="form-actions">
			<button type="submit" class="btn btn-primary">
				<i data-lucide="save" class="icon-sm"></i>
				<%= edit ? "Guardar" : "Crear" %>
			</button>
			<a href="<%= ctx %>/nino" class="btn btn-ghost">Volver</a>
		</div>
	</form>
</div>

<script>
	var ctx = '<%= ctx %>';
	var edit = <%= edit %>;
	var id = <%= edit ? nino.getId() : 0 %>;

	document.getElementById('form').addEventListener('submit', function(e) {
		e.preventDefault();
		var idPuerta = document.getElementById('id_puerta').value;
		if (!idPuerta) {
			var error = document.getElementById('error');
			error.textContent = 'Seleccione una puerta libre';
			error.hidden = false;
			return;
		}
		var url = ctx + '/nino';
		if (edit) {
			url += '?id=' + id;
		}
		var formData = new FormData(this);
		var parametros = new URLSearchParams(formData).toString();

		fetch(url, {
			method: edit ? 'PUT' : 'POST',
			headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
			body: parametros
		}).then(function(res) {
			if (res.ok || res.redirected) {
				location.href = ctx + '/nino';
			} else {
				return res.text().then(function(msg) {
					var error = document.getElementById('error');
					error.textContent = msg;
					error.hidden = false;
				});
			}
		});
	});
</script>

<jsp:include page="/WEB-INF/includes/footer.jsp" />
