<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.fmt" prefix="fmt" %>
<%
    String rolUsuario = (String) request.getAttribute("rolUsuario");
    if (rolUsuario == null) rolUsuario = "";
%>
<jsp:include page="/WEB-INF/includes/header.jsp" />

<div class="page-header">
  <div>
    <h1 class="page-title">Panel de control</h1>
    <p class="page-subtitle">Resumen operativo de Monsters Inc. &middot; <fmt:formatDate value="${fechaHoy}" pattern="dd/MM/yyyy" /></p>
  </div>
  <div class="page-actions">
    <a href="<%= request.getContextPath() %>/asignacion" class="btn btn-primary">
      <i data-lucide="calendar-plus" class="icon-sm" aria-hidden="true"></i> Asignación de hoy
    </a>
  </div>
</div>

<c:if test="${puestosVacios > 0}">
  <div class="alert alert-warning mb-3" role="status">
    <i data-lucide="alert-triangle" class="icon-sm" aria-hidden="true"></i>
    Hay <strong>${puestosVacios}</strong> puesto(s) sin asignar para hoy.
    <a href="<%= request.getContextPath() %>/asignacion" class="link">Completar asignación</a>
  </div>
</c:if>

<div class="card-grid">
  <article class="card card-metric">
    <header class="card-metric-header">
      <h2 class="card-metric-title">Monstruos</h2>
      <i data-lucide="users" class="icon-md" aria-hidden="true"></i>
    </header>
    <div class="card-metric-value">${totalMonstruos != null ? totalMonstruos : 0}</div>
    <footer class="card-metric-footer">
      <a href="<%= request.getContextPath() %>/monster" class="link link-with-icon">Ver listado <i data-lucide="arrow-right" class="icon-sm" aria-hidden="true"></i></a>
    </footer>
  </article>

  <article class="card card-metric">
    <header class="card-metric-header">
      <h2 class="card-metric-title">Puestos</h2>
      <i data-lucide="briefcase" class="icon-md" aria-hidden="true"></i>
    </header>
    <div class="card-metric-value">${totalPuestos != null ? totalPuestos : 0}</div>
    <footer class="card-metric-footer">
      <a href="<%= request.getContextPath() %>/puesto" class="link link-with-icon">Ver listado <i data-lucide="arrow-right" class="icon-sm" aria-hidden="true"></i></a>
    </footer>
  </article>

  <article class="card card-metric">
    <header class="card-metric-header">
      <h2 class="card-metric-title">Puertas</h2>
      <i data-lucide="door-open" class="icon-md" aria-hidden="true"></i>
    </header>
    <div class="card-metric-value">${totalPuertas != null ? totalPuertas : 0}</div>
    <footer class="card-metric-footer">
      <a href="<%= request.getContextPath() %>/puerta" class="link link-with-icon">Ver listado <i data-lucide="arrow-right" class="icon-sm" aria-hidden="true"></i></a>
    </footer>
  </article>

  <article class="card card-metric">
    <header class="card-metric-header">
      <h2 class="card-metric-title">Energía generada hoy</h2>
      <i data-lucide="zap" class="icon-md" aria-hidden="true"></i>
    </header>
    <div class="card-metric-value">${energiaHoy != null ? energiaHoy : 0} <span class="card-metric-unit">kW</span></div>
    <footer class="card-metric-footer">
      <a href="<%= request.getContextPath() %>/resultado" class="link link-with-icon">Ver resultados <i data-lucide="arrow-right" class="icon-sm" aria-hidden="true"></i></a>
    </footer>
  </article>

  <article class="card card-metric">
    <header class="card-metric-header">
      <h2 class="card-metric-title">Puertas asignadas hoy</h2>
      <i data-lucide="calendar-clock" class="icon-md" aria-hidden="true"></i>
    </header>
    <div class="card-metric-value">${puertasAsignadasHoy != null ? puertasAsignadasHoy : 0}</div>
    <footer class="card-metric-footer">
      <a href="<%= request.getContextPath() %>/puerta-asignada" class="link link-with-icon">Ver asignaciones <i data-lucide="arrow-right" class="icon-sm" aria-hidden="true"></i></a>
    </footer>
  </article>

  <article class="card card-metric">
    <header class="card-metric-header">
      <h2 class="card-metric-title">Puertas libres</h2>
      <i data-lucide="door-closed" class="icon-md" aria-hidden="true"></i>
    </header>
    <div class="card-metric-value">${puertasLibres != null ? puertasLibres : 0}</div>
    <footer class="card-metric-footer">
      <span class="link" style="color: var(--color-text-2); cursor: default;">Sin niño asignado</span>
    </footer>
  </article>

  <article class="card card-metric">
    <header class="card-metric-header">
      <h2 class="card-metric-title">Puestos asignados hoy</h2>
      <i data-lucide="calendar-check" class="icon-md" aria-hidden="true"></i>
    </header>
    <div class="card-metric-value">${puestosAsignadosHoy != null ? puestosAsignadosHoy : 0}</div>
    <footer class="card-metric-footer">
      <a href="<%= request.getContextPath() %>/puesto-asignado" class="link link-with-icon">Ver puestos <i data-lucide="arrow-right" class="icon-sm" aria-hidden="true"></i></a>
    </footer>
  </article>

  <article class="card card-metric">
    <header class="card-metric-header">
      <h2 class="card-metric-title">Resultados registrados</h2>
      <i data-lucide="file-text" class="icon-md" aria-hidden="true"></i>
    </header>
    <div class="card-metric-value">${totalResultados != null ? totalResultados : 0}</div>
    <footer class="card-metric-footer">
      <a href="<%= request.getContextPath() %>/resultado" class="link link-with-icon">Ver listado <i data-lucide="arrow-right" class="icon-sm" aria-hidden="true"></i></a>
    </footer>
  </article>
</div>

<div class="dashboard-columns mt-4">
  <section class="card dashboard-panel">
    <header class="dashboard-panel-header">
      <h2 class="dashboard-panel-title"><i data-lucide="bar-chart-3" class="icon-sm" aria-hidden="true"></i> Energía de los últimos 7 días</h2>
    </header>
    <div class="chart-container">
      <canvas id="energiaChart" aria-label="Energía generada por día" role="img"></canvas>
    </div>
  </section>

  <section class="card dashboard-panel">
    <header class="dashboard-panel-header">
      <h2 class="dashboard-panel-title"><i data-lucide="trophy" class="icon-sm" aria-hidden="true"></i> Top monstruos</h2>
      <a href="<%= request.getContextPath() %>/monster?ranking=true" class="link">Ranking completo</a>
    </header>
    <c:choose>
      <c:when test="${empty topMonstruos}">
        <p class="empty-inline">Todavía no hay energía registrada.</p>
      </c:when>
      <c:otherwise>
        <ol class="ranking-list">
          <c:forEach var="m" items="${topMonstruos}" varStatus="s">
            <li class="ranking-item">
              <span class="ranking-position">#${s.count}</span>
              <span class="ranking-name">${m.nombre}</span>
              <span class="ranking-value">${m.energiaTotal} kW</span>
            </li>
          </c:forEach>
        </ol>
      </c:otherwise>
    </c:choose>
  </section>
</div>

<div class="card dashboard-panel mt-4">
  <header class="dashboard-panel-header">
    <h2 class="dashboard-panel-title"><i data-lucide="rocket" class="icon-sm" aria-hidden="true"></i> Acciones rápidas</h2>
  </header>
  <div class="quick-actions">
    <a href="<%= request.getContextPath() %>/monster?new=true" class="quick-action">
      <i data-lucide="user-plus" class="icon-md" aria-hidden="true"></i>
      <span>Nuevo empleado</span>
    </a>
    <a href="<%= request.getContextPath() %>/puerta?new=true" class="quick-action">
      <i data-lucide="door-open" class="icon-md" aria-hidden="true"></i>
      <span>Nueva puerta</span>
    </a>
    <a href="<%= request.getContextPath() %>/puesto?new=true" class="quick-action">
      <i data-lucide="briefcase" class="icon-md" aria-hidden="true"></i>
      <span>Nuevo puesto</span>
    </a>
    <a href="<%= request.getContextPath() %>/asignacion" class="quick-action">
      <i data-lucide="layout-grid" class="icon-md" aria-hidden="true"></i>
      <span>Asignación diaria</span>
    </a>
    <a href="<%= request.getContextPath() %>/nino?new=true" class="quick-action">
      <i data-lucide="baby" class="icon-md" aria-hidden="true"></i>
      <span>Nuevo niño</span>
    </a>
  </div>
</div>

<script src="https://cdn.jsdelivr.net/npm/chart.js@4.4.1/dist/chart.umd.min.js"></script>
<script>
  (function () {
    var labels = [];
    var values = [];
    <c:forEach var="fila" items="${energiaPorDia}">
      labels.push('${fila.fecha}');
      values.push(${fila.total});
    </c:forEach>

    var canvas = document.getElementById('energiaChart');
    if (!canvas || typeof Chart === 'undefined') { return; }

    new Chart(canvas, {
      type: 'bar',
      data: {
        labels: labels,
        datasets: [{
          label: 'kW generados',
          data: values,
          backgroundColor: 'rgba(0, 255, 102, 0.35)',
          borderColor: '#00ff66',
          borderWidth: 1,
          borderRadius: 4
        }]
      },
      options: {
        responsive: true,
        maintainAspectRatio: false,
        plugins: {
          legend: { display: false },
          tooltip: {
            callbacks: {
              label: function (ctx) { return ctx.parsed.y + ' kW'; }
            }
          }
        },
        scales: {
          x: {
            ticks: { color: '#8b949e' },
            grid: { color: 'rgba(48, 54, 61, 0.6)' }
          },
          y: {
            beginAtZero: true,
            ticks: { color: '#8b949e' },
            grid: { color: 'rgba(48, 54, 61, 0.6)' }
          }
        }
      }
    });
  })();
</script>

<jsp:include page="/WEB-INF/includes/footer.jsp" />
