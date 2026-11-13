<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.fmt" prefix="fmt" %>
<jsp:include page="/WEB-INF/includes/header.jsp" />

<div class="page-header">
  <div>
    <h1 class="page-title">Panel de Control: Operario</h1>
    <p class="page-subtitle">Jornada del <fmt:formatDate value="${fechaHoy}" pattern="dd/MM/yyyy" /></p>
  </div>
  <div class="page-actions">
    <a href="<%= request.getContextPath() %>/asignacion" class="btn btn-primary">
      <i data-lucide="layout-grid" class="icon-sm" aria-hidden="true"></i> Ir a la planta
    </a>
  </div>
</div>

<c:if test="${puestosVacios > 0}">
  <div class="alert alert-warning mb-3" role="status">
    <i data-lucide="alert-triangle" class="icon-sm" aria-hidden="true"></i>
    Quedan <strong>${puestosVacios}</strong> puesto(s) sin asignar para hoy.
    <a href="<%= request.getContextPath() %>/asignacion" class="link">Completar ahora</a>
  </div>
</c:if>

<div class="card-grid">
  <article class="card card-metric">
    <header class="card-metric-header">
      <h2 class="card-metric-title">Puestos asignados hoy</h2>
      <i data-lucide="calendar-check" class="icon-md" aria-hidden="true"></i>
    </header>
    <div class="card-metric-value">${puestosAsignadosHoy != null ? puestosAsignadosHoy : 0} <span class="card-metric-unit">/ ${totalPuestos != null ? totalPuestos : 0}</span></div>
    <footer class="card-metric-footer">
      <div class="progress" role="progressbar" aria-valuemin="0" aria-valuemax="100"
           aria-valuenow="${totalPuestos > 0 ? (puestosAsignadosHoy * 100 / totalPuestos) : 0}">
        <div class="progress-bar" style="width: ${totalPuestos > 0 ? (puestosAsignadosHoy * 100 / totalPuestos) : 0}%"></div>
      </div>
    </footer>
  </article>

  <article class="card card-metric">
    <header class="card-metric-header">
      <h2 class="card-metric-title">Puertas asignadas hoy</h2>
      <i data-lucide="door-open" class="icon-md" aria-hidden="true"></i>
    </header>
    <div class="card-metric-value">${puertasAsignadasHoy != null ? puertasAsignadasHoy : 0}</div>
    <footer class="card-metric-footer">
      <a href="<%= request.getContextPath() %>/puerta-asignada" class="link link-with-icon">Ver listado <i data-lucide="arrow-right" class="icon-sm" aria-hidden="true"></i></a>
    </footer>
  </article>

  <article class="card card-metric">
    <header class="card-metric-header">
      <h2 class="card-metric-title">Monstruos en planta</h2>
      <i data-lucide="users" class="icon-md" aria-hidden="true"></i>
    </header>
    <div class="card-metric-value">${monstruosAsignadosHoy != null ? monstruosAsignadosHoy : 0}</div>
    <footer class="card-metric-footer">
      <a href="<%= request.getContextPath() %>/puesto-asignado" class="link link-with-icon">Ver puestos <i data-lucide="arrow-right" class="icon-sm" aria-hidden="true"></i></a>
    </footer>
  </article>

  <article class="card card-metric">
    <header class="card-metric-header">
      <h2 class="card-metric-title">Puestos libres hoy</h2>
      <i data-lucide="circle-dashed" class="icon-md" aria-hidden="true"></i>
    </header>
    <div class="card-metric-value">${puestosVacios != null ? puestosVacios : 0}</div>
    <footer class="card-metric-footer">
      <span class="link" style="color: var(--color-text-2); cursor: default;">Sin monstruo asignado</span>
    </footer>
  </article>
</div>

<div class="card dashboard-panel mt-4">
  <header class="dashboard-panel-header">
    <h2 class="dashboard-panel-title"><i data-lucide="rocket" class="icon-sm" aria-hidden="true"></i> Acciones rápidas</h2>
  </header>
  <div class="quick-actions">
    <a href="<%= request.getContextPath() %>/asignacion" class="quick-action">
      <i data-lucide="layout-grid" class="icon-md" aria-hidden="true"></i>
      <span>Asignar monstruos a puestos</span>
    </a>
    <a href="<%= request.getContextPath() %>/puerta-asignada?new=true" class="quick-action">
      <i data-lucide="door-open" class="icon-md" aria-hidden="true"></i>
      <span>Asignar puertas</span>
    </a>
    <a href="<%= request.getContextPath() %>/puesto-asignado" class="quick-action">
      <i data-lucide="calendar-check" class="icon-md" aria-hidden="true"></i>
      <span>Revisar puestos</span>
    </a>
  </div>
</div>

<div class="card dashboard-panel mt-4">
  <header class="dashboard-panel-header">
    <h2 class="dashboard-panel-title"><i data-lucide="history" class="icon-sm" aria-hidden="true"></i> Últimas asignaciones de hoy</h2>
    <a href="<%= request.getContextPath() %>/puerta-asignada" class="link">Ver todas</a>
  </header>
  <c:choose>
    <c:when test="${empty ultimasAsignaciones}">
      <p class="empty-inline">Aún no hay puertas asignadas para hoy.</p>
    </c:when>
    <c:otherwise>
      <div class="table-wrapper">
        <table class="table">
          <thead>
            <tr>
              <th>Puerta</th>
              <th>Niño</th>
              <th>Puesto</th>
              <th>Monstruo</th>
              <th>Estado</th>
            </tr>
          </thead>
          <tbody>
            <c:forEach var="a" items="${ultimasAsignaciones}">
              <tr>
                <td><strong>P#${a.numeroPuerta}</strong></td>
                <td>${empty a.nombreNino ? 'Sin asignar' : a.nombreNino}</td>
                <td>${a.nombrePuesto}</td>
                <td>${a.nombreMonstruo}</td>
                <td>
                  <span class="badge ${a.estado == 'Completado' ? 'badge-success' : 'badge-pending'}">${a.estado}</span>
                </td>
              </tr>
            </c:forEach>
          </tbody>
        </table>
      </div>
    </c:otherwise>
  </c:choose>
</div>

<jsp:include page="/WEB-INF/includes/footer.jsp" />
