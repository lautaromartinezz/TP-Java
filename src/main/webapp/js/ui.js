(function () {
  'use strict';

  var toastContainer = null;
  var barraCarga = null;
  var formularioPendiente = null;
  var botonPendiente = null;
  var ICONOS = {
    success: 'check-circle',
    error: 'alert-circle',
    warning: 'alert-triangle',
    info: 'info'
  };

  function asegurarBarraCarga() {
    if (barraCarga && document.body.contains(barraCarga)) {
      return barraCarga;
    }
    barraCarga = document.getElementById('ui-loading-bar');
    if (!barraCarga) {
      barraCarga = document.createElement('div');
      barraCarga.id = 'ui-loading-bar';
      barraCarga.className = 'loading-bar';
      barraCarga.setAttribute('aria-hidden', 'true');
      barraCarga.innerHTML = '<span class="loading-bar-fill"></span>';
      document.body.appendChild(barraCarga);
    }
    return barraCarga;
  }

  function mostrarBarraCarga() {
    var barra = asegurarBarraCarga();
    barra.classList.add('active');
    barra.setAttribute('aria-hidden', 'false');
  }

  function ocultarBarraCarga() {
    if (!barraCarga) { return; }
    barraCarga.classList.remove('active');
    barraCarga.setAttribute('aria-hidden', 'true');
  }

  function setLoading(boton, cargando, texto) {
    if (!boton) { return; }

    if (cargando) {
      if (!boton.hasAttribute('data-original-html')) {
        boton.setAttribute('data-original-html', boton.innerHTML);
      }
      boton.classList.add('is-loading');
      boton.disabled = true;
      boton.setAttribute('aria-busy', 'true');
      var etiqueta = texto || boton.getAttribute('data-loading-text') || 'Procesando...';
      boton.innerHTML = '<span class="spinner spinner-sm" aria-hidden="true"></span><span>' + etiqueta + '</span>';
      return;
    }

    boton.classList.remove('is-loading');
    boton.disabled = false;
    boton.removeAttribute('aria-busy');
    var original = boton.getAttribute('data-original-html');
    if (original != null) {
      boton.innerHTML = original;
      boton.removeAttribute('data-original-html');
      if (typeof lucide !== 'undefined') { lucide.createIcons(); }
    }
  }

  function setFormLoading(formulario, cargando, texto) {
    if (!formulario) { return; }
    var boton = formulario.querySelector('button[type="submit"], button:not([type])');
    setLoading(boton, cargando, texto);
    if (cargando) {
      formulario.setAttribute('aria-busy', 'true');
    } else {
      formulario.removeAttribute('aria-busy');
    }
  }

  function asegurarContenedorToast() {
    if (toastContainer && document.body.contains(toastContainer)) {
      return toastContainer;
    }
    toastContainer = document.getElementById('ui-toast-container');
    if (!toastContainer) {
      toastContainer = document.createElement('div');
      toastContainer.id = 'ui-toast-container';
      toastContainer.className = 'toast-container';
      toastContainer.setAttribute('aria-live', 'polite');
      toastContainer.setAttribute('aria-atomic', 'false');
      document.body.appendChild(toastContainer);
    }
    return toastContainer;
  }

  function cerrarToast(toast) {
    if (!toast || !toast.parentNode) { return; }
    toast.classList.add('toast-salida');
    setTimeout(function () {
      if (toast.parentNode) { toast.parentNode.removeChild(toast); }
    }, 180);
  }

  function mostrarToast(opciones) {
    if (typeof opciones === 'string') {
      opciones = { mensaje: opciones };
    }
    opciones = opciones || {};

    var tipo = opciones.tipo || 'info';
    var mensaje = opciones.mensaje || '';
    var duracion = opciones.duracion == null ? 4500 : opciones.duracion;

    var contenedor = asegurarContenedorToast();
    var toast = document.createElement('div');
    toast.className = 'toast toast-' + tipo;
    toast.setAttribute('role', tipo === 'error' ? 'alert' : 'status');

    var icono = document.createElement('i');
    icono.setAttribute('data-lucide', ICONOS[tipo] || 'info');
    icono.setAttribute('aria-hidden', 'true');
    icono.className = 'icon-sm toast-icon';

    var texto = document.createElement('div');
    texto.className = 'toast-mensaje';
    texto.textContent = mensaje;

    var cerrar = document.createElement('button');
    cerrar.type = 'button';
    cerrar.className = 'toast-close';
    cerrar.setAttribute('aria-label', 'Cerrar notificacion');
    cerrar.innerHTML = '&times;';
    cerrar.addEventListener('click', function () { cerrarToast(toast); });

    var progreso = document.createElement('div');
    progreso.className = 'toast-progress';
    if (duracion > 0) {
      progreso.style.animationDuration = duracion + 'ms';
    }

    toast.appendChild(icono);
    toast.appendChild(texto);
    toast.appendChild(cerrar);
    if (duracion > 0) { toast.appendChild(progreso); }
    contenedor.appendChild(toast);

    if (typeof lucide !== 'undefined') { lucide.createIcons(); }

    if (duracion > 0) {
      setTimeout(function () { cerrarToast(toast); }, duracion);
    }
    return toast;
  }

  function mostrarExito(mensaje, duracion) {
    return mostrarToast({ tipo: 'success', mensaje: mensaje, duracion: duracion });
  }

  function mostrarError(mensaje, duracion) {
    return mostrarToast({ tipo: 'error', mensaje: mensaje, duracion: duracion });
  }

  function mostrarAdvertencia(mensaje, duracion) {
    return mostrarToast({ tipo: 'warning', mensaje: mensaje, duracion: duracion });
  }

  function mostrarInfo(mensaje, duracion) {
    return mostrarToast({ tipo: 'info', mensaje: mensaje, duracion: duracion });
  }

  var modalActivo = null;
  var focoAnterior = null;

  function manejarTeclaConfirmacion(e) {
    if (!modalActivo) { return; }
    if (e.key === 'Escape') {
      e.preventDefault();
      cerrarConfirmacion(true);
      return;
    }
    if (e.key !== 'Tab') { return; }

    var focables = Array.from(modalActivo.overlay.querySelectorAll(
      'button, [href], input, select, textarea, [tabindex]:not([tabindex="-1"])'
    )).filter(function (el) { return !el.disabled; });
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

  function cerrarConfirmacion(cancelado) {
    if (!modalActivo) { return; }
    var overlay = modalActivo.overlay;
    var opciones = modalActivo.opciones;
    modalActivo = null;

    document.removeEventListener('keydown', manejarTeclaConfirmacion);
    overlay.classList.remove('active');
    setTimeout(function () {
      if (overlay.parentNode) { overlay.parentNode.removeChild(overlay); }
    }, 200);

    if (focoAnterior && typeof focoAnterior.focus === 'function') {
      focoAnterior.focus();
    }
    focoAnterior = null;

    if (cancelado && typeof opciones.alCancelar === 'function') {
      opciones.alCancelar();
    }
  }

  function mostrarConfirmacion(opciones) {
    opciones = opciones || {};
    if (modalActivo) { cerrarConfirmacion(true); }

    var titulo = opciones.titulo || 'Confirmar accion';
    var mensaje = opciones.mensaje || '';
    var textoConfirmar = opciones.textoConfirmar || 'Confirmar';
    var textoCancelar = opciones.textoCancelar || 'Cancelar';
    var esPeligroso = !!opciones.esPeligroso;

    focoAnterior = document.activeElement;

    var overlay = document.createElement('div');
    overlay.className = 'modal-overlay ui-confirm-overlay';
    overlay.setAttribute('role', 'dialog');
    overlay.setAttribute('aria-modal', 'true');
    overlay.setAttribute('aria-labelledby', 'ui-confirm-titulo');
    overlay.setAttribute('aria-describedby', 'ui-confirm-mensaje');

    var contenido = document.createElement('div');
    contenido.className = 'modal-content ui-confirm-content';

    var header = document.createElement('div');
    header.className = 'modal-header';

    var tituloEl = document.createElement('h3');
    tituloEl.id = 'ui-confirm-titulo';
    tituloEl.className = 'modal-title';
    tituloEl.textContent = titulo;

    var btnX = document.createElement('button');
    btnX.type = 'button';
    btnX.className = 'btn-close';
    btnX.setAttribute('aria-label', 'Cerrar');
    btnX.innerHTML = '<i data-lucide="x" class="icon-sm" aria-hidden="true"></i>';
    btnX.addEventListener('click', function () { cerrarConfirmacion(true); });

    header.appendChild(tituloEl);
    header.appendChild(btnX);

    var body = document.createElement('div');
    body.className = 'modal-body';

    var mensajeEl = document.createElement('p');
    mensajeEl.id = 'ui-confirm-mensaje';
    mensajeEl.className = 'ui-confirm-mensaje';
    mensajeEl.textContent = mensaje;
    body.appendChild(mensajeEl);

    var footer = document.createElement('div');
    footer.className = 'modal-footer';

    var btnCancelar = document.createElement('button');
    btnCancelar.type = 'button';
    btnCancelar.className = 'btn btn-ghost';
    btnCancelar.textContent = textoCancelar;
    btnCancelar.addEventListener('click', function () { cerrarConfirmacion(true); });

    var btnConfirmar = document.createElement('button');
    btnConfirmar.type = 'button';
    btnConfirmar.className = 'btn ' + (esPeligroso ? 'btn-danger-solid' : 'btn-primary');
    btnConfirmar.textContent = textoConfirmar;
    btnConfirmar.addEventListener('click', function () {
      var callback = opciones.alConfirmar;
      cerrarConfirmacion(false);
      if (typeof callback === 'function') { callback(); }
    });

    footer.appendChild(btnCancelar);
    footer.appendChild(btnConfirmar);

    contenido.appendChild(header);
    contenido.appendChild(body);
    contenido.appendChild(footer);
    overlay.appendChild(contenido);

    overlay.addEventListener('click', function (e) {
      if (e.target === overlay) { cerrarConfirmacion(true); }
    });

    document.body.appendChild(overlay);
    modalActivo = { overlay: overlay, opciones: opciones };
    document.addEventListener('keydown', manejarTeclaConfirmacion);

    requestAnimationFrame(function () { overlay.classList.add('active'); });
    if (typeof lucide !== 'undefined') { lucide.createIcons(); }
    btnCancelar.focus();
  }

  function esEnlaceNavegable(anchor) {
    if (!anchor || anchor.target === '_blank' || anchor.hasAttribute('download')) { return false; }
    var href = anchor.getAttribute('href');
    if (!href || href.charAt(0) === '#' || /^(javascript|mailto|tel):/i.test(href)) { return false; }
    var destino;
    try {
      destino = new URL(anchor.href, window.location.href);
    } catch (e) {
      return false;
    }
    return destino.origin === window.location.origin;
  }

  document.addEventListener('DOMContentLoaded', function () {
    var toggle = document.getElementById('nav-toggle');
    var lista = document.getElementById('app-nav-list');

    function cerrarMenu() {
      if (!toggle || !lista) { return; }
      lista.classList.remove('open');
      toggle.classList.remove('is-open');
      toggle.setAttribute('aria-expanded', 'false');
      toggle.setAttribute('aria-label', 'Abrir menú de navegación');
      toggle.innerHTML = '<i data-lucide="menu" class="icon-md" aria-hidden="true"></i>';
      if (typeof lucide !== 'undefined') { lucide.createIcons(); }
    }

    if (toggle && lista) {
      toggle.addEventListener('click', function (e) {
        e.stopPropagation();
        var abierto = lista.classList.toggle('open');
        toggle.classList.toggle('is-open', abierto);
        toggle.setAttribute('aria-expanded', abierto ? 'true' : 'false');
        toggle.setAttribute('aria-label', abierto ? 'Cerrar menú de navegación' : 'Abrir menú de navegación');
        toggle.innerHTML = '<i data-lucide="' + (abierto ? 'x' : 'menu') + '" class="icon-md" aria-hidden="true"></i>';
        if (typeof lucide !== 'undefined') { lucide.createIcons(); }
      });

      lista.addEventListener('click', function (e) {
        if (e.target.closest && e.target.closest('a')) { cerrarMenu(); }
      });

      document.addEventListener('click', function (e) {
        if (!toggle.contains(e.target) && !lista.contains(e.target)) { cerrarMenu(); }
      });
    }

    document.addEventListener('click', function (e) {
      if (e.defaultPrevented || e.button !== 0 || e.metaKey || e.ctrlKey || e.shiftKey || e.altKey) { return; }
      var anchor = e.target.closest ? e.target.closest('a') : null;
      if (!esEnlaceNavegable(anchor)) { return; }
      mostrarBarraCarga();
    }, true);

    document.addEventListener('submit', function (e) {
      var formulario = e.target;
      if (!formulario || formulario.tagName !== 'FORM' || formulario.hasAttribute('data-no-loading')) { return; }
      mostrarBarraCarga();
      formularioPendiente = formulario;
      botonPendiente = formulario.querySelector('button[type="submit"], button:not([type])');
      var evento = e;
      setTimeout(function () {
        if (formularioPendiente !== formulario) { return; }
        if (!evento.defaultPrevented) {
          setLoading(botonPendiente, true, botonPendiente && botonPendiente.getAttribute('data-loading-text'));
        } else {
          formularioPendiente = null;
          botonPendiente = null;
        }
      }, 0);
    }, true);

    if (typeof window.fetch === 'function') {
      var fetchNativo = window.fetch.bind(window);
      window.fetch = function () {
        var formulario = formularioPendiente;
        var boton = botonPendiente;
        formularioPendiente = null;
        botonPendiente = null;

        if (formulario && boton && !boton.classList.contains('is-loading')) {
          setLoading(boton, true, boton.getAttribute('data-loading-text'));
        }

        mostrarBarraCarga();
        var promesa = fetchNativo.apply(null, arguments);
        promesa.then(function (respuesta) {
          ocultarBarraCarga();
          if (!respuesta.ok && !respuesta.redirected && formulario) {
            setFormLoading(formulario, false);
          }
        }, function () {
          ocultarBarraCarga();
          if (formulario) { setFormLoading(formulario, false); }
        });
        return promesa;
      };
    }

    window.addEventListener('pageshow', function () {
      ocultarBarraCarga();
      formularioPendiente = null;
      botonPendiente = null;
    });

    window.addEventListener('load', ocultarBarraCarga);
  });

  window.UI = {
    mostrarToast: mostrarToast,
    mostrarExito: mostrarExito,
    mostrarError: mostrarError,
    mostrarAdvertencia: mostrarAdvertencia,
    mostrarInfo: mostrarInfo,
    mostrarConfirmacion: mostrarConfirmacion,
    showLoading: mostrarBarraCarga,
    hideLoading: ocultarBarraCarga,
    setLoading: setLoading,
    setFormLoading: setFormLoading
  };

  window.mostrarToast = mostrarToast;
  window.mostrarExito = mostrarExito;
  window.mostrarError = mostrarError;
  window.mostrarAdvertencia = mostrarAdvertencia;
  window.mostrarInfo = mostrarInfo;
  window.mostrarConfirmacion = mostrarConfirmacion;
})();
