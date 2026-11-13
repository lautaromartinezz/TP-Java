<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%
  String ctx = request.getContextPath();
  String path = request.getRequestURI();
  if (path.startsWith(ctx)) { path = path.substring(ctx.length()); }
  String queryString = request.getQueryString();
  
  // Recuperamos los datos inyectados por el AuthFilter
  String nombreUsuario = (String) request.getAttribute("usuarioLogueado");
  String rolUsuario = (String) request.getAttribute("rolUsuario");
  
  if (nombreUsuario == null) nombreUsuario = "Empleado";
  if (rolUsuario == null) rolUsuario = "";

  String appTitle;
  if (rolUsuario.equals("admin")) {
    appTitle = "MONSTER INC. · Panel de Control · Admin";
  } else if (rolUsuario.equals("operario")) {
    appTitle = "MONSTER INC. · Panel de Control · Operario";
  } else if (rolUsuario.equals("monstruo")) {
    appTitle = "MONSTER INC. · Nivel de Sustos";
  } else {
    appTitle = "MONSTER INC.";
  }

  String pageStylesheet = (String) request.getAttribute("pageStylesheet");
%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1.0">
<title><%= appTitle %></title>
<link rel="preconnect" href="https://rsms.me/">
<link rel="stylesheet" href="https://rsms.me/inter/inter.css">
<link rel="stylesheet" href="<%= ctx %>/css/app.css?v=4">
<% if (pageStylesheet != null && !pageStylesheet.isEmpty()) { %>
<link rel="stylesheet" href="<%= ctx %>/css/<%= pageStylesheet %>?v=4">
<% } %>
<script src="https://unpkg.com/lucide@latest/dist/umd/lucide.js" defer></script>
</head>
<body>
<header class="app-header">
  <a href="<%= ctx %>/dashboard" class="app-logo" aria-label="Ir al inicio del panel"><%= appTitle %></a>
  
  <div class="app-header-actions">
      <span class="app-user"><%= nombreUsuario %> (<%= rolUsuario.toUpperCase() %>)</span>
      <a href="<%= ctx %>/Logout" class="app-logout" aria-label="Cerrar sesión">
          <i data-lucide="log-out" class="icon-sm" aria-hidden="true"></i> Salir
      </a>
      <button type="button" class="nav-toggle" id="nav-toggle" aria-expanded="false" aria-controls="app-nav-list" aria-label="Abrir menú de navegación">
          <i data-lucide="menu" class="icon-md" aria-hidden="true"></i>
      </button>
  </div>
</header>
<nav class="app-nav" aria-label="Navegación principal">
  <ul class="app-nav-list" id="app-nav-list">
    <!-- El dashboard (Inicio) lo ven todos -->
    <li>
      <a href="<%= ctx %>/dashboard" class="app-nav-link <%= path.equals("/dashboard") ? "active" : "" %>">
        <i data-lucide="layout-dashboard" class="icon-sm"></i> Inicio
      </a>
    </li>
    <li>
      <a href="<%= ctx %>/monster?ranking=true" class="app-nav-link <%= path.equals("/monster") && queryString != null && queryString.contains("ranking=true") ? "active" : "" %>">
        <i data-lucide="trophy" class="icon-sm"></i> Ranking
      </a>
    </li>

    <!-- Solo ADMIN -->
    <% if (rolUsuario.equals("admin")) { %>
    <li>
      <a href="<%= ctx %>/monster" class="app-nav-link <%= path.equals("/monster") && (queryString == null || !queryString.contains("ranking=true")) ? "active" : "" %>">
        <i data-lucide="users" class="icon-sm"></i> Empleados
      </a>
    </li>
    <li>
      <a href="<%= ctx %>/nino" class="app-nav-link <%= path.equals("/nino") ? "active" : "" %>">
        <i data-lucide="baby" class="icon-sm"></i> Niños
      </a>
    </li>
    <li>
      <a href="<%= ctx %>/puesto" class="app-nav-link <%= path.equals("/puesto") ? "active" : "" %>">
        <i data-lucide="briefcase" class="icon-sm"></i> Puestos
      </a>
    </li>
    <li>
      <a href="<%= ctx %>/resultado" class="app-nav-link <%= path.equals("/resultado") ? "active" : "" %>">
        <i data-lucide="file-text" class="icon-sm"></i> Resultados
      </a>
    </li>
    <li>
      <a href="<%= ctx %>/miedo" class="app-nav-link <%= path.equals("/miedo") ? "active" : "" %>">
        <i data-lucide="file-text" class="icon-sm"></i> Miedos
      </a>
    </li>
    <% } %>

    <!-- ADMIN y OPERARIO -->
    <% if (rolUsuario.equals("admin") || rolUsuario.equals("operario")) { %>
    <li>
      <a href="<%= ctx %>/asignacion" class="app-nav-link <%= path.equals("/asignacion") ? "active" : "" %>">
        <i data-lucide="layout-grid" class="icon-sm"></i> Asignación diaria
      </a>
    </li>
    <li>
      <a href="<%= ctx %>/puesto-asignado" class="app-nav-link <%= path.equals("/puesto-asignado") ? "active" : "" %>">
        <i data-lucide="calendar-check" class="icon-sm"></i> Puestos asignados
      </a>
    </li>
    <li>
      <a href="<%= ctx %>/puerta-asignada" class="app-nav-link <%= path.equals("/puerta-asignada") ? "active" : "" %>">
        <i data-lucide="calendar-clock" class="icon-sm"></i> Puertas asignadas
      </a>
    </li>
    <% } %>

    <!-- ADMIN -->
    <% if (rolUsuario.equals("admin")) { %>
    <li>
      <a href="<%= ctx %>/puerta" class="app-nav-link <%= path.equals("/puerta") ? "active" : "" %>">
        <i data-lucide="door-open" class="icon-sm"></i> Puertas
      </a>
    </li>
    <% } %>

 
    <% if (rolUsuario.equals("monstruo")) { %>
    <li>
      <a href="<%= ctx %>/resultado" class="app-nav-link <%= path.equals("/resultado") ? "active" : "" %>">
        <i data-lucide="file-text" class="icon-sm"></i> Resultados
      </a>
    </li>
    <% } %>
    
  </ul>
</nav>
<main class="app-main">