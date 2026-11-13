<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.fmt" prefix="fmt" %>
<%
	String ctx = request.getContextPath();
%>
<jsp:include page="/WEB-INF/includes/header.jsp" />

<div class="page-header">
	<div>
		<h1 class="page-title">Ranking de monstruos</h1>
		<p class="page-subtitle">Energía generada, cantidad de sustos y promedio por susto.</p>
	</div>
	<div class="page-actions">
		<a href="<%= ctx %>/dashboard" class="btn btn-ghost">
			<i data-lucide="arrow-left" class="icon-sm" aria-hidden="true"></i>
			Volver al panel
		</a>
	</div>
</div>

<form class="ranking-controls" method="get" action="<%= ctx %>/monster">
	<input type="hidden" name="ranking" value="true">

	<label class="ranking-field">
		<span class="form-label">Ordenar por</span>
		<select name="sort" class="form-select">
			<option value="energia_desc" ${sort == 'energia_desc' ? 'selected' : ''}>Energía: mayor a menor</option>
			<option value="energia_asc" ${sort == 'energia_asc' ? 'selected' : ''}>Energía: menor a mayor</option>
			<option value="sustos_desc" ${sort == 'sustos_desc' ? 'selected' : ''}>Sustos: mayor a menor</option>
			<option value="sustos_asc" ${sort == 'sustos_asc' ? 'selected' : ''}>Sustos: menor a mayor</option>
			<option value="promedio_desc" ${sort == 'promedio_desc' ? 'selected' : ''}>Promedio: mayor a menor</option>
			<option value="promedio_asc" ${sort == 'promedio_asc' ? 'selected' : ''}>Promedio: menor a mayor</option>
			<option value="nombre_asc" ${sort == 'nombre_asc' ? 'selected' : ''}>Nombre: A-Z</option>
			<option value="nombre_desc" ${sort == 'nombre_desc' ? 'selected' : ''}>Nombre: Z-A</option>
			<option value="legajo_asc" ${sort == 'legajo_asc' ? 'selected' : ''}>Legajo: menor a mayor</option>
			<option value="legajo_desc" ${sort == 'legajo_desc' ? 'selected' : ''}>Legajo: mayor a menor</option>
		</select>
	</label>

	<label class="ranking-field">
		<span class="form-label">Desde</span>
		<input type="date" name="desde" class="form-input" value="${desde}">
	</label>

	<label class="ranking-field">
		<span class="form-label">Hasta</span>
		<input type="date" name="hasta" class="form-input" value="${hasta}">
	</label>

	<button type="submit" class="btn btn-primary">
		<i data-lucide="filter" class="icon-sm" aria-hidden="true"></i>
		Aplicar
	</button>
	<a href="<%= ctx %>/monster?ranking=true" class="btn btn-ghost">
		<i data-lucide="rotate-ccw" class="icon-sm" aria-hidden="true"></i>
		Limpiar
	</a>
</form>

<div id="ranking-content" aria-live="polite">
<c:choose>
	<c:when test="${empty monsters}">
		<div class="empty-state">
			<i data-lucide="trophy" class="empty-state-icon" aria-hidden="true"></i>
			<p>No hay datos para rankear todavía.</p>
		</div>
	</c:when>
	<c:otherwise>
		<section class="ranking-podium" aria-label="Podio de los mejores monstruos">
			<c:forEach var="m" items="${monsters}" varStatus="s" begin="0" end="2">
				<article class="card podium-card ${s.index == 0 ? 'gold' : s.index == 1 ? 'silver' : 'bronze'} ${m.id == idMonstruo ? 'is-self' : ''}">
					<div class="podium-medal" aria-hidden="true">${s.index + 1}</div>
					<span class="ranking-avatar podium-avatar" aria-hidden="true">${m.iniciales}</span>
					<h2 class="podium-name">${m.nombre}</h2>
					<p class="podium-meta">Legajo ${m.legajo} &middot; ${empty m.rolNombre ? 'Sin rol' : m.rolNombre}</p>
					<div class="podium-stats">
						<span><strong>${m.energiaTotal}</strong> kW</span>
						<span><strong>${m.cantidadSustos}</strong> sustos</span>
						<span><strong><fmt:formatNumber value="${m.promedioEnergia}" pattern="0.0" /></strong> kW prom.</span>
					</div>
					<c:if test="${m.id == idMonstruo}">
						<span class="ranking-badge">Vos</span>
					</c:if>
				</article>
			</c:forEach>
		</section>

		<div class="table-wrapper mt-3">
			<table class="table ranking-table">
				<thead>
					<tr>
						<th>#</th>
						<th>Monstruo</th>
						<th>Legajo</th>
						<th>Rol</th>
						<th>Sustos</th>
						<th>Energía total</th>
						<th>Promedio</th>
						<th>Progreso</th>
					</tr>
				</thead>
				<tbody>
					<c:forEach var="m" items="${monsters}" varStatus="s">
						<tr class="${m.id == idMonstruo ? 'ranking-self' : ''}">
							<td><span class="ranking-position">#${s.count}</span></td>
							<td>
								<div class="ranking-person">
									<span class="ranking-avatar" aria-hidden="true">${m.iniciales}</span>
									<span class="ranking-name">${m.nombre}</span>
									<c:if test="${m.id == idMonstruo}">
										<span class="ranking-badge">Vos</span>
									</c:if>
								</div>
							</td>
							<td>${m.legajo}</td>
							<td>${empty m.rolNombre ? 'Sin rol' : m.rolNombre}</td>
							<td>${m.cantidadSustos}</td>
							<td><span class="ranking-energy">${m.energiaTotal} kW</span></td>
							<td><fmt:formatNumber value="${m.promedioEnergia}" pattern="0.0" /> kW</td>
							<td>
								<div class="ranking-progress" role="progressbar"
									aria-valuemin="0" aria-valuemax="${maxEnergia}" aria-valuenow="${m.energiaTotal}">
									<div class="ranking-progress-bar" style="width: ${maxEnergia > 0 ? (m.energiaTotal * 100 / maxEnergia) : 0}%"></div>
								</div>
							</td>
						</tr>
					</c:forEach>
				</tbody>
			</table>
		</div>
	</c:otherwise>
</c:choose>
</div>

<script>
	(function () {
		var form = document.querySelector('.ranking-controls');
		var content = document.getElementById('ranking-content');
		if (!form || !content || !window.fetch || !window.DOMParser) { return; }

		var cargando = false;

		function skeletonHtml() {
			var filas = '';
			for (var i = 0; i < 8; i++) {
				filas += '<tr class="skeleton-row">' +
					'<td><span class="skeleton skeleton-line w-10"></span></td>' +
					'<td><div class="ranking-person"><span class="skeleton skeleton-avatar"></span><span class="skeleton skeleton-line w-60"></span></div></td>' +
					'<td><span class="skeleton skeleton-line w-30"></span></td>' +
					'<td><span class="skeleton skeleton-line w-30"></span></td>' +
					'<td><span class="skeleton skeleton-line w-20"></span></td>' +
					'<td><span class="skeleton skeleton-line w-30"></span></td>' +
					'<td><span class="skeleton skeleton-line w-30"></span></td>' +
					'<td><span class="skeleton skeleton-line w-80"></span></td>' +
				'</tr>';
			}
			return '<div class="ranking-skeleton" aria-hidden="true">' +
				'<div class="ranking-skeleton-podium">' +
					'<div class="skeleton skeleton-card"></div>'.repeat(3) +
				'</div>' +
				'<div class="table-wrapper"><table class="table"><tbody>' + filas + '</tbody></table></div>' +
			'</div>';
		}

		form.addEventListener('submit', function (evento) {
			evento.preventDefault();
			if (cargando) { return; }
			cargando = true;

			var contenidoAnterior = content.innerHTML;
			var parametros = new URLSearchParams(new FormData(form));
			['desde', 'hasta'].forEach(function (clave) {
				if (!parametros.get(clave)) { parametros.delete(clave); }
			});
			var query = parametros.toString();
			var url = form.action + (query ? '?' + query : '');

			content.innerHTML = skeletonHtml();
			content.setAttribute('aria-busy', 'true');
			if (window.UI) {
				UI.setFormLoading(form, true, 'Actualizando...');
				UI.showLoading();
			}

			fetch(url, { headers: { 'X-Requested-With': 'XMLHttpRequest' } })
				.then(function (res) {
					if (!res.ok) { throw new Error('No se pudo actualizar el ranking'); }
					return res.text();
				})
				.then(function (html) {
					var doc = new DOMParser().parseFromString(html, 'text/html');
					var nuevo = doc.getElementById('ranking-content');
					if (!nuevo) { throw new Error('Respuesta inválida'); }

					content.classList.remove('content-enter');
					content.innerHTML = nuevo.innerHTML;
					void content.offsetWidth;
					content.classList.add('content-enter');
					if (window.lucide) { lucide.createIcons(); }
					history.pushState(null, '', url);
					if (window.UI) {
						UI.hideLoading();
						UI.setFormLoading(form, false);
					}
				})
				.catch(function () {
					content.innerHTML = contenidoAnterior;
					if (window.UI) {
						UI.hideLoading();
						UI.setFormLoading(form, false);
						UI.mostrarError('No se pudo actualizar el ranking.');
					}
				})
				.finally(function () {
					cargando = false;
					content.removeAttribute('aria-busy');
				});
		});
	})();
</script>

<jsp:include page="/WEB-INF/includes/footer.jsp" />
