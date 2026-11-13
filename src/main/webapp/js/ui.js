(function () {
  'use strict';

  var toastContainer = null;
  var ICONOS = {
    success: 'check-circle',
    error: 'alert-circle',
    warning: 'alert-triangle',
    info: 'info'
  };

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

    toast.appendChild(icono);
    toast.appendChild(texto);
    toast.appendChild(cerrar);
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

  window.UI = {
    mostrarToast: mostrarToast,
    mostrarExito: mostrarExito,
    mostrarError: mostrarError,
    mostrarAdvertencia: mostrarAdvertencia,
    mostrarInfo: mostrarInfo,
    mostrarConfirmacion: mostrarConfirmacion
  };

  window.mostrarToast = mostrarToast;
  window.mostrarExito = mostrarExito;
  window.mostrarError = mostrarError;
  window.mostrarAdvertencia = mostrarAdvertencia;
  window.mostrarInfo = mostrarInfo;
  window.mostrarConfirmacion = mostrarConfirmacion;
})();
