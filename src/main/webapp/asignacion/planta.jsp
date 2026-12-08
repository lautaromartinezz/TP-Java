<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="java.util.LinkedList" %>
<%@ page import="entities.Monster" %>
<%@ page import="entities.Miedo" %>
<%@ page import="entities.Puerta" %>
<%@ page import="entities.Nino" %>
<%@ page import="util.HtmlUtil" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<% String ctx = request.getContextPath(); %>
<% request.setAttribute("pageStylesheet", "asignacion.css"); %>

<jsp:include page="/WEB-INF/includes/header.jsp" />

<div class="page-header">
	<h1 class="page-title">Planta de Sustos</h1>
	<div class="page-actions">
		<div class="fecha-wrapper">
			<label for="buscador-fecha" class="visually-hidden">Fecha de asignación</label>
			<i data-lucide="calendar" aria-hidden="true" class="icon-sm"></i>
			<input type="date" id="buscador-fecha" name="fecha" value="${fechaMostrada}">
			<button type="button" id="btn-ir-fecha" class="btn btn-ghost" disabled>Ir</button>
		</div>
		<c:choose>
			<c:when test="${esEditable}">
				<span class="badge badge-edit">MODO EDICIÓN</span>
			</c:when>
			<c:when test="${esHoy}">
				<span class="badge badge-success">CONFIRMADO</span>
				<a href="<%= ctx %>/asignacion?fecha=${fechaMostrada}&editar=true" class="btn btn-primary">
					<i data-lucide="pencil" aria-hidden="true" class="icon-sm"></i> Editar Asignaciones
				</a>
			</c:when>
			<c:otherwise>
				<span class="badge badge-read">HISTORIAL DE LECTURA</span>
			</c:otherwise>
		</c:choose>
	</div>
</div>

<c:if test="${param.success == 'true'}">
	<div class="alert alert-success planta-alert" role="status">Asignaciones registradas correctamente.</div>
</c:if>
<c:if test="${param.compat == 'false'}">
	<div class="alert alert-error planta-alert" role="alert">Algunas puertas fueron omitidas: el monstruo no comparte ningún miedo con el niño de esas puertas.</div>
</c:if>

<div class="alert alert-info planta-alert" role="note">
	<i data-lucide="info" aria-hidden="true" class="icon-sm"></i>
	<span>Un monstruo solo puede asignarse a puertas cuyo niño tema al menos uno de sus miedos. Las puertas incompatibles aparecen marcadas y no se pueden seleccionar.</span>
</div>

<c:choose>
	<c:when test="${empty puestos}">
		<div class="empty-state">
			<i data-lucide="layout-grid" aria-hidden="true" class="empty-state-icon"></i>
			<p>No hay puestos configurados todavía.</p>
			<a href="<%= ctx %>/puesto" class="btn btn-primary">Ir a Puestos</a>
		</div>
	</c:when>

	<c:when test="${esEditable}">
		<form id="form-planta" method="post" action="<%= ctx %>/asignacion">
			<input type="hidden" name="fecha" value="${fechaMostrada}">
			<div class="planta-grid">
				<c:forEach var="puesto" items="${puestos}">
					<%-- Verificar si alguna puerta asignada a este puesto ya tiene resultado --%>
					<c:set var="puestoTieneResultados" value="false" />
					<c:forEach var="p" items="${puertasDelDia[puesto.id]}">
						<c:if test="${puertasConResultado != null && puertasConResultado.contains(p.id)}">
							<c:set var="puestoTieneResultados" value="true" />
						</c:if>
					</c:forEach>

					<div class="card puesto-card">
						<input type="hidden" name="puestosActivos" value="${puesto.id}">
						<h3 class="puesto-title">Estación #${puesto.id} - ${puesto.nombre}</h3>
						<c:if test="${not empty puesto.ubicacion}">
							<p class="puesto-ubicacion">${puesto.ubicacion}</p>
						</c:if>

						<div class="form-group">
							<label class="form-label" for="select-monster-${puesto.id}">Asignar Monstruo:</label>
							<select id="select-monster-${puesto.id}" class="form-select select-monster"
									name="idMonster_${puesto.id}" data-puesto="${puesto.id}"
									data-valor-anterior="${monstruosDelDia[puesto.id]}"
									${puestoTieneResultados ? 'disabled' : ''}
									onchange="actualizarMonstruos(this)">
								<option value="">-- Seleccionar --</option>
								<c:forEach var="monstruo" items="${monstruos}">
									<option value="${monstruo.id}" ${monstruosDelDia[puesto.id] == monstruo.id ? 'selected' : ''}>${monstruo.nombre} (Legajo ${monstruo.legajo})</option>
								</c:forEach>
							</select>
							<c:if test="${puestoTieneResultados}">
								<input type="hidden" name="idMonster_${puesto.id}" value="${monstruosDelDia[puesto.id]}">
								<p class="form-help">Este monstruo ya registró sustos hoy y no puede cambiarse.</p>
							</c:if>
							<div id="miedos-monster-${puesto.id}" class="miedos-monstruo" aria-live="polite" aria-atomic="true"></div>
						</div>

						<div class="form-group">
							<button type="button" class="btn btn-ghost btn-agregar-puertas" id="btn-puertas-${puesto.id}" ${empty monstruosDelDia[puesto.id] ? 'disabled' : ''} onclick="abrirModal(${puesto.id})">
								<i data-lucide="plus" aria-hidden="true" class="icon-sm"></i> Agregar Puertas
							</button>
							<div class="lista-puertas" id="lista-puertas-${puesto.id}" aria-live="polite">
								<c:choose>
									<c:when test="${not empty puertasDelDia[puesto.id]}">
										<c:forEach var="p" items="${puertasDelDia[puesto.id]}">
											<c:set var="tieneRes" value="${puertasConResultado != null && puertasConResultado.contains(p.id)}" />
											<div class="puerta-wrapper" data-tiene-resultado="${tieneRes}">
												<span class="puerta-badge" title="${tieneRes ? 'Puerta con resultado registrado (no se puede quitar)' : ''}">
													<i data-lucide="door-closed" aria-hidden="true" class="icon-sm"></i> P#${p.numero}
													<c:if test="${!tieneRes}">
														<button type="button" class="btn-quitar-puerta" aria-label="Quitar puerta ${p.numero}" onclick="removerPuerta(this, '${puesto.id}')">&times;</button>
													</c:if>
												</span>
												<input type="hidden" name="puertas_${puesto.id}" value="${p.id}" data-numero="${p.numero}" data-tiene-resultado="${tieneRes}">
											</div>
										</c:forEach>
									</c:when>
									<c:otherwise>
										<span class="lista-vacia">Sin puertas asignadas...</span>
									</c:otherwise>
								</c:choose>
							</div>
						</div>
					</div>
				</c:forEach>
			</div>

			<div class="planta-footer">
				<p class="planta-resumen" id="resumen-asignacion">Sin asignaciones todavía.</p>
				<button type="submit" id="btn-confirmar" class="btn btn-primary btn-lg">
					<i data-lucide="save" aria-hidden="true" class="icon-sm"></i> Confirmar Asignaciones de Planta
				</button>
			</div>
		</form>

		<div id="puertasModal" class="modal-overlay" role="dialog" aria-modal="true" aria-labelledby="modal-titulo">
			<div class="modal-content">
				<div class="modal-header">
					<h3 id="modal-titulo" class="modal-title">Seleccionar Puertas</h3>
					<button type="button" class="btn-close" id="modal-cerrar" onclick="cerrarModal()" aria-label="Cerrar">
						<i data-lucide="x" aria-hidden="true" class="icon-sm"></i>
					</button>
				</div>
				<div class="modal-body">
					<p class="modal-help">
						Estado de cada puerta:
						<span class="compat-si">Compatible</span>,
						<span class="compat-no">Sin miedos en común</span> o
						<span class="compat-neutro">Sin niño asignado</span>.
					</p>
					<div id="modal-puertas-container" class="modal-puertas-container"></div>
				</div>
				<div class="modal-footer">
					<button type="button" class="btn btn-ghost" onclick="cerrarModal()">Cancelar</button>
					<button type="button" class="btn btn-primary" onclick="guardarPuertas()">
						<i data-lucide="check" aria-hidden="true" class="icon-sm"></i> Confirmar Puertas
					</button>
				</div>
			</div>
		</div>
	</c:when>

	<c:otherwise>
		<div class="planta-grid">
			<c:forEach var="puesto" items="${puestos}">
				<div class="card puesto-card puesto-card-read">
					<h3 class="puesto-title">Estación #${puesto.id} - ${puesto.nombre}</h3>
					<div class="form-group">
						<label class="form-label">Monstruo Asignado:</label>
						<div class="monstruo-asignado">
							<c:choose>
								<c:when test="${not empty monstruosDelDia[puesto.id]}">
									<c:forEach var="m" items="${monstruos}">
										<c:if test="${m.id == monstruosDelDia[puesto.id]}">${m.nombre}</c:if>
									</c:forEach>
								</c:when>
								<c:otherwise>Sin Asignar</c:otherwise>
							</c:choose>
						</div>
					</div>
					<div class="form-group">
						<label class="form-label">Puertas Trabajadas:</label>
						<div class="lista-puertas">
							<c:choose>
								<c:when test="${not empty puertasDelDia[puesto.id]}">
									<c:forEach var="p" items="${puertasDelDia[puesto.id]}">
										<span class="puerta-badge">P#${p.numero}</span>
									</c:forEach>
								</c:when>
								<c:otherwise>
									<span class="lista-vacia">Ninguna puerta asignada</span>
								</c:otherwise>
							</c:choose>
						</div>
					</div>
				</div>
			</c:forEach>
		</div>
	</c:otherwise>
</c:choose>

<%
	LinkedList<Monster> monstruos = (LinkedList<Monster>) request.getAttribute("monstruos");
	LinkedList<Puerta> puertas = (LinkedList<Puerta>) request.getAttribute("puertas");
%>
<script>
	var monstruosData = {};
	<%
		if (monstruos != null) {
			for (Monster m : monstruos) {
				StringBuilder miedos = new StringBuilder();
				StringBuilder miedosTexto = new StringBuilder();
				if (m.getMiedos() != null) {
					boolean first = true;
					for (Miedo mie : m.getMiedos()) {
						if (!first) { miedos.append(","); miedosTexto.append(", "); }
						first = false;
						miedos.append(mie.getId());
						miedosTexto.append(HtmlUtil.escapeJs(mie.getNombre()));
					}
				}
	%>
	monstruosData['<%= m.getId() %>'] = { nombre: '<%= HtmlUtil.escapeJs(m.getNombre()) %>', miedos: [<%= miedos.toString() %>], miedosTexto: '<%= miedosTexto.toString() %>' };
	<%
			}
		}
	%>

	var puertasData = [];
	<%
		if (puertas != null) {
			for (Puerta p : puertas) {
				Nino n = p.getNino();
				String ninoNombre = n != null ? HtmlUtil.escapeJs(n.getNombre()) : "";
				StringBuilder miedos = new StringBuilder();
				StringBuilder miedosTexto = new StringBuilder();
				if (n != null && n.getMiedos() != null) {
					boolean first = true;
					for (Miedo mie : n.getMiedos()) {
						if (!first) { miedos.append(","); miedosTexto.append(", "); }
						first = false;
						miedos.append(mie.getId());
						miedosTexto.append(HtmlUtil.escapeJs(mie.getNombre()));
					}
				}
	%>
	puertasData.push({ id: '<%= p.getId() %>', numero: '<%= HtmlUtil.escapeJs(p.getNumero()) %>', nino: '<%= ninoNombre %>', miedos: [<%= miedos.toString() %>], miedosTexto: '<%= miedosTexto.toString() %>' });
	<%
			}
		}
	%>

	var puestoActualModal = null;
	var focoAnteriorModal = null;

	function miedosDeMonstruo(idMonster) {
		var m = monstruosData[idMonster];
		return m ? m.miedos : [];
	}

	function esCompatible(miedosMonster, miedosNino) {
		var ninoComoTexto = miedosNino.map(String);
		for (var i = 0; i < miedosMonster.length; i++) {
			if (ninoComoTexto.indexOf(String(miedosMonster[i])) !== -1) { return true; }
		}
		return false;
	}

	function pintarMiedosMonstruo(puestoId) {
		var select = document.getElementById('select-monster-' + puestoId);
		var cont = document.getElementById('miedos-monster-' + puestoId);
		if (!select || !cont) { return; }
		var m = monstruosData[select.value];
		if (!m) { cont.innerHTML = ''; return; }
		var texto = '';
		if (m.miedos.length === 0) {
			texto = '<span class="compat-no">Sin miedos cargados: no podrá asignarse a ninguna puerta.</span>';
		} else {
			(m.miedosTexto || '').split(', ').filter(Boolean).forEach(function (nombre) {
				texto += '<span class="miedo-chip">' + nombre + '</span>';
			});
		}
		cont.innerHTML = '<span class="miedos-label">Miedos del monstruo:</span>' + texto;
	}

	function actualizarResumen() {
		var resumen = document.getElementById('resumen-asignacion');
		if (!resumen) { return; }
		var conMonstruo = Array.from(document.querySelectorAll('.select-monster')).filter(function (s) { return s.value !== ''; }).length;
		var totalPuertas = document.querySelectorAll('.puerta-wrapper').length;
		if (conMonstruo === 0) {
			resumen.textContent = 'Sin asignaciones todavía.';
			return;
		}
		resumen.textContent = '';
		var strong = document.createElement('strong');
		strong.textContent = conMonstruo + ' puesto(s)';
		resumen.appendChild(strong);
		resumen.appendChild(document.createTextNode(' con monstruo asignado y ' + totalPuertas + ' puerta(s) seleccionada(s).'));
	}

	function actualizarBotonPuertas(select) {
		if (!select) { return; }
		var idPuesto = select.getAttribute('data-puesto');
		var boton = document.getElementById('btn-puertas-' + idPuesto);
		if (!boton) { return; }
		var tieneMonstruo = select.value !== '';
		boton.disabled = !tieneMonstruo;
		boton.setAttribute('aria-disabled', tieneMonstruo ? 'false' : 'true');
		boton.title = tieneMonstruo ? '' : 'Selecciona un monstruo para elegir puertas';
	}

	function actualizarMonstruos(selectCambiado) {
		var todosLosSelects = document.querySelectorAll('.select-monster');
		var seleccionados = Array.from(todosLosSelects).map(function (s) { return s.value; }).filter(function (v) { return v !== ''; });

		todosLosSelects.forEach(function (select) {
			Array.from(select.options).forEach(function (option) {
				if (option.value === '') { return; }
				option.disabled = seleccionados.includes(option.value) && select.value !== option.value;
			});
			actualizarBotonPuertas(select);
		});

		if (!selectCambiado) { return; }

		var idPuesto = selectCambiado.getAttribute('data-puesto');
		var lista = document.getElementById('lista-puertas-' + idPuesto);
		var tienePuertas = lista && lista.querySelectorAll('.puerta-wrapper').length > 0;
		var valorAnterior = selectCambiado.getAttribute('data-valor-anterior') || '';

		if (tienePuertas) {
			mostrarConfirmacion({
				titulo: 'Cambiar de monstruo',
				mensaje: 'Al cambiar el monstruo se quitarán las puertas asignadas a esta estación.',
				textoConfirmar: 'Continuar',
				textoCancelar: 'Cancelar',
				esPeligroso: true,
				alConfirmar: function () {
					lista.innerHTML = '<span class="lista-vacia">Sin puertas asignadas...</span>';
					selectCambiado.setAttribute('data-valor-anterior', selectCambiado.value);
					pintarMiedosMonstruo(idPuesto);
					actualizarResumen();
				},
				alCancelar: function () {
					selectCambiado.value = valorAnterior;
					actualizarMonstruos();
					pintarMiedosMonstruo(idPuesto);
					actualizarResumen();
					actualizarBotonPuertas(selectCambiado);
				}
			});
			return;
		}

		selectCambiado.setAttribute('data-valor-anterior', selectCambiado.value);
		pintarMiedosMonstruo(idPuesto);
		actualizarResumen();
	}

	function htmlPuertaBadge(idPuesto, idPuerta, numero, bloqueada) {
		var btnQuitar = bloqueada
			? ''
			: '<button type="button" class="btn-quitar-puerta" aria-label="Quitar puerta ' + numero + '" onclick="removerPuerta(this, \'' + idPuesto + '\')">&times;</button>';
		var titleAttr = bloqueada ? ' title="Puerta con resultado registrado (no se puede quitar)"' : '';
		return '<div class="puerta-wrapper" data-tiene-resultado="' + (bloqueada ? 'true' : 'false') + '">' +
			'<span class="puerta-badge"' + titleAttr + '>' +
				'<i data-lucide="door-closed" aria-hidden="true" class="icon-sm"></i> P#' + numero +
				btnQuitar +
			'</span>' +
			'<input type="hidden" name="puertas_' + idPuesto + '" value="' + idPuerta + '" data-numero="' + numero + '" data-tiene-resultado="' + (bloqueada ? 'true' : 'false') + '">' +
		'</div>';
	}

	function abrirModal(idPuesto) {
		var selectMonster = document.getElementById('select-monster-' + idPuesto);
		if (!selectMonster) { return; }

		var idMonster = selectMonster.value;
		if (!idMonster) {
			mostrarAdvertencia('Selecciona un monstruo para elegir puertas compatibles.');
			return;
		}

		puestoActualModal = idPuesto;
		focoAnteriorModal = document.activeElement;

		var contenedor = document.getElementById('modal-puertas-container');
		contenedor.innerHTML = '';

		var miedosMonster = miedosDeMonstruo(idMonster);

		var inputsPuertas = document.querySelectorAll('input[name^="puertas_"]');
		var puertasEnUso = Array.from(inputsPuertas)
			.filter(function (input) { return input.name !== 'puertas_' + idPuesto; })
			.map(function (input) { return String(input.value); });

		var misPuertasInputs = document.querySelectorAll('input[name="puertas_' + idPuesto + '"]');
		var misPuertasActuales = Array.from(misPuertasInputs).map(function (i) { return String(i.value); });
		var misPuertasBloqueadas = Array.from(misPuertasInputs)
			.filter(function (i) { return i.getAttribute('data-tiene-resultado') === 'true'; })
			.map(function (i) { return String(i.value); });

		var partes = [];
		var mostradas = 0;

		puertasData.forEach(function (p) {
			var idPuertaStr = String(p.id);
			if (puertasEnUso.includes(idPuertaStr)) { return; }

			var clase = 'sin-nino';
			var estadoClase = 'compat-neutro';
			var estadoTexto = 'Sin niño asignado';
			var habilitada = false;

			if (p.nino) {
				var compatible = esCompatible(miedosMonster, p.miedos);
				habilitada = compatible;
				if (compatible) {
					clase = 'compatible';
					estadoClase = 'compat-si';
					estadoTexto = 'Compatible';
				} else {
					clase = 'incompatible';
					estadoClase = 'compat-no';
					estadoTexto = 'Sin miedos en común';
				}
			}

			var esBloqueada = misPuertasBloqueadas.includes(idPuertaStr);
			var isChecked = misPuertasActuales.includes(idPuertaStr) ? 'checked' : '';
			var disabled = (habilitada && !esBloqueada) ? '' : 'disabled';
			if (esBloqueada) {
				estadoTexto += ' (ya tiene resultado)';
			}

			var miedosTexto = p.nino ? (p.miedosTexto || 'Sin miedos cargados') : '-';
			var chips = miedosTexto.split(', ').filter(Boolean).map(function (m) {
				return '<span class="miedo-chip">' + m + '</span>';
			}).join('');

			partes.push(
				'<label class="puerta-opcion ' + clase + '">' +
					'<input type="checkbox" class="chk-modal-puerta" value="' + idPuertaStr + '" data-numero="' + p.numero + '" data-bloqueada="' + esBloqueada + '" ' + isChecked + ' ' + disabled + '>' +
					'<div class="puerta-opcion-body">' +
						'<div class="puerta-opcion-titulo"><strong>Puerta #' + p.numero + '</strong> &middot; <span class="' + estadoClase + '">' + estadoTexto + '</span></div>' +
						'<div class="puerta-opcion-sub">Niño: ' + (p.nino || 'Sin asignar') + '</div>' +
						'<div class="puerta-opcion-miedos">' + chips + '</div>' +
					'</div>' +
				'</label>'
			);
			mostradas++;
		});

		contenedor.innerHTML = mostradas === 0
			? '<p class="modal-vacio">No hay puertas disponibles para mostrar.</p>'
			: partes.join('');

		var modal = document.getElementById('puertasModal');
		modal.classList.add('active');
		document.addEventListener('keydown', manejarTeclaModal);
		var cerrar = document.getElementById('modal-cerrar');
		if (cerrar) { cerrar.focus(); }
	}

	function manejarTeclaModal(e) {
		if (e.key === 'Escape') {
			cerrarModal();
			return;
		}
		if (e.key !== 'Tab') { return; }

		var modal = document.getElementById('puertasModal');
		if (!modal) { return; }
		var focables = Array.from(modal.querySelectorAll('button, [href], input, select, textarea, [tabindex]:not([tabindex="-1"])'))
			.filter(function (el) { return !el.disabled; });
		if (focables.length === 0) { return; }

		var primero = focables[0];
		var ultimo = focables[focables.length - 1];
		if (e.shiftKey && document.activeElement === primero) {
			e.preventDefault();
			ultimo.focus();
		} else if (!e.shiftKey && document.activeElement === ultimo) {
			e.preventDefault();
			primero.focus();
		}
	}

	function cerrarModal() {
		var modal = document.getElementById('puertasModal');
		if (modal) { modal.classList.remove('active'); }
		document.removeEventListener('keydown', manejarTeclaModal);
		if (focoAnteriorModal && typeof focoAnteriorModal.focus === 'function') {
			focoAnteriorModal.focus();
		}
		focoAnteriorModal = null;
		puestoActualModal = null;
	}

	function guardarPuertas() {
		if (puestoActualModal == null) { return; }
		var idPuesto = puestoActualModal;
		var checkboxes = document.querySelectorAll('.chk-modal-puerta:checked');
		var listaUI = document.getElementById('lista-puertas-' + idPuesto);

		var html = '';
		checkboxes.forEach(function (chk) {
			var bloqueada = chk.getAttribute('data-bloqueada') === 'true';
			html += htmlPuertaBadge(idPuesto, chk.value, chk.getAttribute('data-numero'), bloqueada);
		});

		listaUI.innerHTML = html || '<span class="lista-vacia">Sin puertas asignadas...</span>';
		if (typeof lucide !== 'undefined') { lucide.createIcons(); }
		actualizarResumen();
		cerrarModal();
	}

	function removerPuerta(botonCruz, idPuesto) {
		var wrapper = botonCruz.closest('.puerta-wrapper');
		if (wrapper) {
			if (wrapper.getAttribute('data-tiene-resultado') === 'true') { return; }
			wrapper.remove();
		}

		var listaUI = document.getElementById('lista-puertas-' + idPuesto);
		if (listaUI && listaUI.querySelectorAll('.puerta-wrapper').length === 0) {
			listaUI.innerHTML = '<span class="lista-vacia">Sin puertas asignadas...</span>';
		}
		actualizarResumen();
	}

	document.addEventListener('DOMContentLoaded', function () {
		actualizarMonstruos();
		document.querySelectorAll('.select-monster').forEach(function (s) {
			pintarMiedosMonstruo(s.getAttribute('data-puesto'));
		});
		actualizarResumen();

		var inputFecha = document.getElementById('buscador-fecha');
		var btnIr = document.getElementById('btn-ir-fecha');
		if (inputFecha && btnIr) {
			inputFecha.addEventListener('change', function () { btnIr.disabled = false; });
			btnIr.addEventListener('click', function () {
				window.location.href = '<%= ctx %>/asignacion?fecha=' + encodeURIComponent(inputFecha.value);
			});
		}

		var modal = document.getElementById('puertasModal');
		if (modal) {
			modal.addEventListener('click', function (e) {
				if (e.target === modal) { cerrarModal(); }
			});
		}

		function restaurarBotonConfirmar() {
			var btn = document.getElementById('btn-confirmar');
			if (!btn) { return; }
			btn.disabled = false;
			btn.innerHTML = '<i data-lucide="save" aria-hidden="true" class="icon-sm"></i> Confirmar Asignaciones de Planta';
			if (typeof lucide !== 'undefined') { lucide.createIcons(); }
		}

		var formPlanta = document.getElementById('form-planta');
		if (formPlanta) {
			formPlanta.addEventListener('submit', function (evento) {
				evento.preventDefault();

				fetch(formPlanta.action, {
					method: 'POST',
					headers: {
						'Accept': 'application/json',
						'Content-Type': 'application/x-www-form-urlencoded;charset=UTF-8',
						'X-Requested-With': 'XMLHttpRequest'
					},
					body: new URLSearchParams(new FormData(formPlanta)).toString()
				})
					.then(function (res) {
						var tipo = res.headers.get('Content-Type') || '';
						if (tipo.indexOf('application/json') !== -1) {
							return res.json().then(function (data) { return { ok: res.ok, data: data }; });
						}
						return res.text().then(function (texto) {
							return { ok: res.ok, data: { ok: res.ok, error: texto } };
						});
					})
					.then(function (resultado) {
						var data = resultado.data || {};
						if (resultado.ok && data.ok !== false) {
							mostrarExito('Asignaciones guardadas correctamente.');
							if (data.huboIncompatibles) {
								mostrarAdvertencia('Algunas puertas fueron omitidas por incompatibilidad de miedos.');
							}
							var urlDestino = '<%= ctx %>/asignacion?fecha=${fechaMostrada}&success=true';
							if (data.huboIncompatibles) {
								urlDestino += '&compat=false';
							}
							setTimeout(function () { window.location.href = urlDestino; }, 700);
						} else {
							mostrarError(data.error || 'No se pudieron guardar las asignaciones.');
							restaurarBotonConfirmar();
						}
					})
					.catch(function () {
						mostrarError('No se pudo conectar con el servidor.');
						restaurarBotonConfirmar();
					});
			});
		}
	});
</script>
<jsp:include page="/WEB-INF/includes/footer.jsp" />