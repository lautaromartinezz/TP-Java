<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="java.util.LinkedList" %>
<%@ page import="entities.Nino" %>
<%@ page import="entities.Miedo" %>
<%@ page import="util.HtmlUtil" %>
<%
	String ctx = request.getContextPath();
%>
<jsp:include page="/WEB-INF/includes/header.jsp" />

<div class="page-header">
	<h1 class="page-title">Niños</h1>
	<div class="page-actions">
		<a href="<%= ctx %>/nino?new=true" class="btn btn-primary">
			<i data-lucide="plus" class="icon-sm"></i>
			Nuevo niño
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
	LinkedList<Nino> ninos = (LinkedList<Nino>) request.getAttribute("ninos");
	if (ninos == null || ninos.isEmpty()) {
%>
	<div class="empty-state">
		<i data-lucide="baby" class="empty-state-icon"></i>
		<p>No hay niños cargados todavía.</p>
	</div>
<%
	} else {
%>
	<div class="table-wrapper mt-3">
		<table class="table">
			<thead>
				<tr>
					<th>ID</th>
					<th>Nombre</th>
					<th>Fecha nac.</th>
					<th>Edad</th>
					<th>Puerta</th>
					<th>Miedos</th>
					<th>Acciones</th>
				</tr>
			</thead>
			<tbody>
				<%
					for (Nino n : ninos) {
						String safeNombre = HtmlUtil.escapeHtml(n.getNombre());
						String safeJsNombre = HtmlUtil.escapeJs(n.getNombre());
						String puerta = n.getPuerta() != null ? n.getPuerta().getNumero() : "";
						StringBuilder miedos = new StringBuilder();
						if (n.getMiedos() != null) {
							for (Miedo mie : n.getMiedos()) {
								if (miedos.length() > 0) { miedos.append(", "); }
								miedos.append(mie.getNombre());
							}
						}
				%>
				<tr>
					<td><%= n.getId() %></td>
					<td><%= safeNombre %></td>
					<td><%= n.getFechaNacimientoFormateada() %></td>
					<td><%= n.getEdad() %> años</td>
					<td><%= HtmlUtil.escapeHtml(puerta) %></td>
					<td><%= HtmlUtil.escapeHtml(miedos.length() == 0 ? "Sin miedos" : miedos.toString()) %></td>
					<td class="actions">
						<a href="<%= ctx %>/nino?id=<%= n.getId() %>" class="btn btn-ghost">
							<i data-lucide="pencil" class="icon-sm"></i>
							Editar
						</a>
						<button type="button" class="btn btn-danger" onclick="eliminar('<%= n.getId() %>', '<%= safeJsNombre %>')">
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
			titulo: 'Eliminar niño',
			mensaje: '¿Eliminar a ' + nombre + '? La puerta quedara libre.',
			textoConfirmar: 'Eliminar',
			esPeligroso: true,
			alConfirmar: function() {
				fetch('<%= ctx %>/nino?id=' + id, { method: 'DELETE' })
					.then(function(res) {
						if (res.ok || res.redirected) {
							mostrarExito('Niño eliminado correctamente.');
							setTimeout(function() { location.href = '<%= ctx %>/nino'; }, 700);
						} else {
							return res.text().then(function(msg) {
								mostrarError(msg || 'No se pudo eliminar el niño.');
							});
						}
					})
					.catch(function() { mostrarError('No se pudo conectar con el servidor.'); });
			}
		});
	}
</script>

<jsp:include page="/WEB-INF/includes/footer.jsp" />
