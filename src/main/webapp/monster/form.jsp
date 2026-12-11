<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="entities.Monster" %>
<%@ page import="entities.Usuario" %>
<%@ page import="util.HtmlUtil" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%
	Monster monster = (Monster) request.getAttribute("monster");
	Usuario usuario = (Usuario) request.getAttribute("usuario");
	boolean edit = monster != null && monster.getId() > 0;
	String ctx = request.getContextPath();
	String nombre = edit ? monster.getNombre() : "";
	String rolActual = (usuario != null) ? usuario.getRolNombre() : "";
	String generatedPassword = (String) request.getAttribute("generatedPassword");
	String passwordValue = (!edit && generatedPassword != null) ? generatedPassword : "";
%>
<c:set var="rolActual" value="<%= rolActual %>" />
<jsp:include page="/WEB-INF/includes/header.jsp" />

<div class="page-header">
	<h1 class="page-title"><%= edit ? "Editar empleado #" + monster.getId() : "Nuevo empleado" %></h1>
</div>

<div class="card card-form">
	<form id="form" class="form" method="post" action="<%= ctx %>/monster">
		<div class="form-group">
			<label class="form-label" for="nombre">Nombre</label>
			<input class="form-input" type="text" id="nombre" name="nombre" value="<%= HtmlUtil.escapeHtml(nombre) %>" required>
		</div>
		<% if (edit) { %>
		<div class="form-group">
			<label class="form-label">Legajo</label>
			<input class="form-input" type="text" value="<%= monster.getLegajo() %>" disabled>
			<p class="form-help">El legajo se genera automáticamente y no se modifica.</p>
		</div>
		<% } %>
		<div style="display: flex; gap: 15px; margin-top: 15px;">
			<div class="form-group" style="flex: 1;">
				<label class="form-label" for="password">Contraseña</label>
				<input class="form-input" type="text" id="password" name="password"
				       value="<%= HtmlUtil.escapeHtml(passwordValue) %>"
				       <%= edit ? "placeholder=\"Dejar vacío para mantener la actual\"" : "required" %>
				       style="font-family: monospace;">
			</div>

			<div class="form-group" style="flex: 1;">
				<label class="form-label" for="rol">Rol del Sistema</label>
				<select class="form-input" id="rol" name="rol" required>
					<option value="">-- Seleccione --</option>
					<c:forEach var="rol" items="${roles}">
						<option value="${rol.nombre}" ${rol.nombre == rolActual ? 'selected' : ''}>${rol.nombre} (${rol.descripcion})</option>
					</c:forEach>
				</select>
			</div>
		</div>
		<div class="form-group" style="margin-top: 20px;">
			<p class="form-label" style="margin-bottom: 8px;">Miedos que domina (solo aplica a asustadores)</p>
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
			<a href="<%= ctx %>/monster" class="btn btn-ghost">Volver</a>
		</div>
	</form>
</div>

<script>
	var ctx = '<%= ctx %>';
	var edit = <%= edit %>;
	var id = <%= edit ? monster.getId() : 0 %>;

	document.getElementById('form').addEventListener('submit', function(e) {
		e.preventDefault();
		var rol = document.getElementById('rol').value;
		if (!rol) {
			var error = document.getElementById('error');
			error.textContent = 'Seleccione un rol';
			error.hidden = false;
			return;
		}
		var url = ctx + '/monster';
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
				location.href = ctx + '/monster';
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