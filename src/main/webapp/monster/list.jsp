<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="java.util.LinkedList" %>
<%@ page import="entities.Monster" %>
<%@ page import="entities.Miedo" %>
<%@ page import="util.HtmlUtil" %>
<%
	String ctx = request.getContextPath();
%>
<jsp:include page="/WEB-INF/includes/header.jsp" />

<div class="page-header">
	<h1 class="page-title">Empleados / Monstruos</h1>
	<div class="page-actions">
		<a href="<%= ctx %>/monster?ranking=true" class="btn btn-ghost">
			<i data-lucide="trophy" class="icon-sm"></i>
			Ranking por energía
		</a>
		<a href="<%= ctx %>/monster?new=true" class="btn btn-primary">
			<i data-lucide="plus" class="icon-sm"></i>
			Nuevo empleado
		</a>
	</div>
</div>

<%
	String error = (String) request.getAttribute("error");
	if (error != null) {
%>
	<p class="alert alert-error"><%= HtmlUtil.escapeHtml(error) %></p>
<%
	}
%>

<%
	LinkedList<Monster> monsters = (LinkedList<Monster>) request.getAttribute("monsters");
	if (monsters == null || monsters.isEmpty()) {
%>
	<div class="empty-state">
		<i data-lucide="users" class="empty-state-icon"></i>
		<p>No hay empleados cargados todavía.</p>
	</div>
<%
	} else {
%>
	<div class="table-wrapper mt-3">
		<table class="table">
			<thead>
				<tr>
					<th>ID</th>
					<th>Legajo</th>
					<th>Nombre</th>
					<th>Rol</th>
					<th>Miedos</th>
					<th>Acciones</th>
				</tr>
			</thead>
			<tbody>
				<%
					for (Monster m : monsters) {
						String safeNombre = HtmlUtil.escapeHtml(m.getNombre());
						String safeJsNombre = HtmlUtil.escapeJs(m.getNombre());
						StringBuilder miedos = new StringBuilder();
						if (m.getMiedos() != null) {
							for (Miedo mie : m.getMiedos()) {
								if (miedos.length() > 0) { miedos.append(", "); }
								miedos.append(mie.getNombre());
							}
						}
				%>
				<tr>
					<td><%= m.getId() %></td>
					<td><strong><%= m.getLegajo() %></strong></td>
					<td><%= safeNombre %></td>
					<td><%= HtmlUtil.escapeHtml(m.getRolNombre() == null ? "" : m.getRolNombre()) %></td>
					<td><%= HtmlUtil.escapeHtml(miedos.length() == 0 ? "Sin miedos" : miedos.toString()) %></td>
					<td class="actions">
						<a href="<%= ctx %>/monster?id=<%= m.getId() %>" class="btn btn-ghost">
							<i data-lucide="pencil" class="icon-sm"></i>
							Editar
						</a>
						<button type="button" class="btn btn-danger" onclick="eliminar('<%= m.getId() %>', '<%= safeJsNombre %>')">
							<i data-lucide="trash-2" class="icon-sm"></i>
							Eliminar
						</button>
					</td>
				</tr>
				<%
					}
				%>
			</tbody>
		</table>
	</div>
<%
	}
%>

<script>
	function eliminar(id, nombre) {
		mostrarConfirmacion({
			titulo: 'Eliminar empleado',
			mensaje: '¿Eliminar a ' + nombre + '? Esta acción no se puede deshacer.',
			textoConfirmar: 'Eliminar',
			esPeligroso: true,
			alConfirmar: function() {
				fetch('<%= ctx %>/monster?id=' + id, { method: 'DELETE' })
					.then(function(res) {
						if (res.ok || res.redirected) {
							mostrarExito('Empleado eliminado correctamente.');
							setTimeout(function() { location.href = '<%= ctx %>/monster'; }, 700);
						} else {
							return res.text().then(function(msg) {
								mostrarError(msg || 'No se pudo eliminar el empleado.');
							});
						}
					})
					.catch(function() { mostrarError('No se pudo conectar con el servidor.'); });
			}
		});
	}
</script>

<jsp:include page="/WEB-INF/includes/footer.jsp" />
