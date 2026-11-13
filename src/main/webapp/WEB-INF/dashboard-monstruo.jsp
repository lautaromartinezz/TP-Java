<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.fmt" prefix="fmt" %>
<jsp:include page="/WEB-INF/includes/header.jsp" />

<div class="page-header">
  <div>
    <h1 class="page-title">Panel de Control: Nivel de Sustos</h1>
    <p class="page-subtitle">Jornada del <fmt:formatDate value="${fechaHoy}" pattern="dd/MM/yyyy" /></p>
  </div>
  <div class="page-actions">
    <a href="<%= request.getContextPath() %>/resultado?action=mis_sustos" class="btn btn-ghost">
      <i data-lucide="history" class="icon-sm" aria-hidden="true"></i> Mis asignaciones
    </a>
  </div>
</div>

<div class="card-grid">
  <article class="card card-metric">
    <header class="card-metric-header">
      <h2 class="card-metric-title">Promedio de energía por susto</h2>
      <i data-lucide="trending-up" class="icon-md" style="color: #e3b341;" aria-hidden="true"></i>
    </header>
    <div class="card-metric-value">${promedioMonstruo != null ? promedioMonstruo : 0} <span class="card-metric-unit">kW</span></div>
    <footer class="card-metric-footer">
      <span class="link" style="color: var(--color-text-2); cursor: default;">
        Media planta: ${promedioPlanta != null ? promedioPlanta : 0} kW ·
        <c:choose>
          <c:when test="${promedioMonstruo >= promedioPlanta}">
            <span style="color: #10b981;">Por encima de la media</span>
          </c:when>
          <c:otherwise>
            <span style="color: #ef4444;">Por debajo de la media</span>
          </c:otherwise>
        </c:choose>
      </span>
    </footer>
  </article>

  <article class="card card-metric">
    <header class="card-metric-header">
      <h2 class="card-metric-title">Puertas pendientes (Hoy)</h2>
      <i data-lucide="door-closed" class="icon-md" style="color: #00ff66;" aria-hidden="true"></i>
    </header>
    <div class="card-metric-value">${puertasHoy != null ? puertasHoy : 0}</div>
    <footer class="card-metric-footer">
      <a href="<%= request.getContextPath() %>/resultado?action=mis_sustos" class="link link-with-icon">
        Ver todas las asignaciones
        <i data-lucide="arrow-right" class="icon-sm" aria-hidden="true"></i>
      </a>
    </footer>
  </article>

  <article class="card card-metric">
    <header class="card-metric-header">
      <h2 class="card-metric-title">Energía generada</h2>
      <i data-lucide="battery-charging" class="icon-md" style="color: #e3b341;" aria-hidden="true"></i>
    </header>
    <div class="card-metric-value">${energiaTotal != null ? energiaTotal : 0} <span class="card-metric-unit">kW</span></div>
    <footer class="card-metric-footer">
      <span class="link" style="color: var(--color-text-2); cursor: default;">Acumulado histórico</span>
    </footer>
  </article>
</div>

<div class="card dashboard-panel mt-4">
  <header class="dashboard-panel-header">
    <h2 class="dashboard-panel-title"><i data-lucide="list-todo" class="icon-sm" aria-hidden="true"></i> Próximos Objetivos (Sustos Pendientes)</h2>
  </header>

  <c:choose>
    <c:when test="${empty listaPuertasPendientes}">
      <div class="empty-inline">
        <i data-lucide="check-circle" class="icon-md" style="color: #00ff66;" aria-hidden="true"></i>
        No tienes puertas asignadas pendientes para hoy. ¡Buen trabajo!
      </div>
    </c:when>
    <c:otherwise>
      <div class="table-wrapper">
        <table class="table">
          <thead>
            <tr>
              <th>Nº Puerta</th>
              <th>Nombre del niño</th>
              <th>Puesto / Estación</th>
              <th>Compatibilidad</th>
              <th style="text-align: right;">Acción</th>
            </tr>
          </thead>
          <tbody>
            <c:forEach var="puerta" items="${listaPuertasPendientes}">
              <tr>
                <td style="font-weight: bold;">
                  <i data-lucide="door-open" class="icon-sm" style="vertical-align: middle; margin-right: 5px; color: #00ff66;" aria-hidden="true"></i>
                  ${puerta.numeroPuerta}
                </td>
                <td>${empty puerta.nombreNino ? 'Sin asignar' : puerta.nombreNino}</td>
                <td>${puerta.nombrePuesto}</td>
                <td>
                  <c:choose>
                    <c:when test="${puerta.compatible}">
                      <span class="badge badge-success">Compatible</span>
                    </c:when>
                    <c:otherwise>
                      <span class="badge badge-danger">Sin miedos en común</span>
                    </c:otherwise>
                  </c:choose>
                </td>
                <td style="text-align: right;">
                  <button type="button" onclick="abrirModalSusto('${puerta.idAsignacion}', '${puerta.numeroPuerta}')" class="btn btn-primary">
                    <i data-lucide="zap" class="icon-sm" style="margin-right: 5px;" aria-hidden="true"></i> Cargar Susto
                  </button>
                </td>
              </tr>
            </c:forEach>
          </tbody>
        </table>
      </div>
    </c:otherwise>
  </c:choose>
</div>

<div id="modalSusto" class="modal-overlay">
  <div class="modal-content">

    <div class="modal-header">
      <h3 class="modal-title">Registrar Energía Generada</h3>
      <button type="button" class="btn-close" onclick="cerrarModalSusto()" aria-label="Cerrar">
        <i data-lucide="x" class="icon-md" aria-hidden="true"></i>
      </button>
    </div>

    <div class="modal-body">
      <form action="<%= request.getContextPath() %>/resultado" method="POST" class="form">
        <input type="hidden" name="action" value="insert">
        <input type="hidden" name="id_puerta_asignada" id="modal_id_asignacion">

        <p style="margin-bottom: 20px; color: var(--color-text-2); font-size: 0.9rem;">
          Ingresa los kilovatios (kW) extraídos del objetivo en la <strong id="modal_txt_puerta" style="color: var(--color-accent);"></strong>.
        </p>

        <div class="form-group">
          <label for="energia" class="form-label">Energía Recolectada (kW)</label>
          <input type="number" id="energia" name="energia_generada" class="form-input" required min="0" max="1000" placeholder="Ej: 150">
        </div>

        <div class="form-actions mt-4" style="justify-content: flex-end;">
          <button type="button" class="btn btn-ghost" onclick="cerrarModalSusto()">Cancelar</button>
          <button type="submit" class="btn btn-primary">
            <i data-lucide="save" class="icon-sm" aria-hidden="true"></i> Guardar Susto
          </button>
        </div>
      </form>
    </div>

  </div>
</div>

<div class="card dashboard-panel mt-4">
  <header class="dashboard-panel-header">
    <h2 class="dashboard-panel-title"><i data-lucide="history" class="icon-sm" aria-hidden="true"></i> Últimos sustos realizados</h2>
    <a href="<%= request.getContextPath() %>/resultado" class="link link-with-icon">
      Ver historial completo <i data-lucide="arrow-right" class="icon-sm" aria-hidden="true"></i>
    </a>
  </header>

  <div class="table-wrapper">
    <table class="table">
      <thead>
        <tr>
          <th>Fecha</th>
          <th>Nº Puerta</th>
          <th>Puesto</th>
          <th style="text-align: right;">Energía (kW)</th>
        </tr>
      </thead>
      <tbody>
        <c:forEach var="susto" items="${ultimosSustos}">
          <tr>
            <td style="color: var(--color-text-2);">${susto.fecha}</td>
            <td style="font-weight: 500;">${susto.numeroPuerta}</td>
            <td style="color: var(--color-text-2);">${susto.nombrePuesto}</td>
            <td style="text-align: right; color: var(--color-accent); font-weight: bold;">${susto.energiaGenerada}</td>
          </tr>
        </c:forEach>
        <c:if test="${empty ultimosSustos}">
          <tr><td colspan="4" class="empty-state">Aún no has registrado sustos.</td></tr>
        </c:if>
      </tbody>
    </table>
  </div>
</div>

<script>
  function abrirModalSusto(idAsignacion, numeroPuerta) {
    document.getElementById('modal_id_asignacion').value = idAsignacion;
    document.getElementById('modal_txt_puerta').textContent = 'Puerta Nº ' + numeroPuerta;
    document.getElementById('modalSusto').classList.add('active');
  }

  function cerrarModalSusto() {
    document.getElementById('modalSusto').classList.remove('active');
    document.getElementById('energia').value = '';
  }

  document.getElementById('modalSusto').addEventListener('click', function(e) {
    if (e.target === this) {
      cerrarModalSusto();
    }
  });
</script>
<jsp:include page="/WEB-INF/includes/footer.jsp" />
