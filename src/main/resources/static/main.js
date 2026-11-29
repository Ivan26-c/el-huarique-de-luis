// ============================================================================
// main.js — El Huarique de Luis
// ----------------------------------------------------------------------------
// PARTE DE PERCY (login y cierre de sesión):
//   - Bloque A: "Limpieza de sesión simulada" (líneas con localStorage).
//   - Bloque B: "Menú móvil" (selector navLinks, líneas marcadas).
//   - Bloque C: "Validación y reapertura del modal de login".
// Lo demás (scroll, botón volver arriba, año, reservas, eliminar, estados)
// NO es de Percy: no lo modifiques, lo revisa cada integrante según su parte.
// ============================================================================

document.addEventListener('DOMContentLoaded', () => {
  'use strict';

  // ---------- BLOQUE A (PERCY): limpieza de la sesión simulada ----------
  // Antes el login guardaba 'userLogged' y 'userEmail' en localStorage para
  // simular una sesión. Ahora la sesión la controla Spring Security (cookie),
  // así que estas dos líneas ya no sirven. Se eliminaron del proyecto porque
  // ningún otro archivo las lee.
  // localStorage.removeItem('userLogged');   <- eliminado
  // localStorage.removeItem('userEmail');    <- eliminado

  const header = document.querySelector('.site-header');
  const backToTopBtn = document.getElementById('btnBackToTop');

  // (No es de Percy) Cambia la cabecera y muestra el botón "volver arriba".
  window.addEventListener('scroll', () => {
    if (window.scrollY > 50) {
      header?.classList.add('scrolled');
      backToTopBtn?.classList.add('active');
    } else {
      header?.classList.remove('scrolled');
      backToTopBtn?.classList.remove('active');
    }
  });

  // ---------- BLOQUE B (PERCY): menú móvil ----------
  // Al tocar un enlace dentro del menú colapsable, el menú se cierra solo.
  // Se amplió el selector para incluir:
  //   - '#navbarContent a[href^="#"]': el enlace "Panel Trabajador" del móvil.
  //   - '#navbarContent button[data-bs-target="#loginModal"]': el botón
  //     "Iniciar Sesión" del móvil, para que el menú no quede abierto detrás
  //     del modal.
  // (Los enlaces de navegación originales siguen igual.)
  const navLinks = document.querySelectorAll(
    '.navbar-nav .nav-link, .btn-reserva-nav, #navbarContent a[href^="#"], #navbarContent button[data-bs-target="#loginModal"]'
  );
  const navbarCollapse = document.querySelector('.navbar-collapse');

  navLinks.forEach((link) => {
    link.addEventListener('click', () => {
      if (navbarCollapse && navbarCollapse.classList.contains('show')) {
        const bsCollapse = bootstrap.Collapse.getInstance(navbarCollapse);
        if (bsCollapse) {
          bsCollapse.hide();
        }
      }
    });
  });

  // (No es de Percy) Botón "volver arriba".
  if (backToTopBtn) {
    backToTopBtn.addEventListener('click', () => {
      window.scrollTo({ top: 0, behavior: 'smooth' });
    });
  }

  // (No es de Percy) Año del pie de página.
  const yearSpan = document.getElementById('currentYear');
  if (yearSpan) {
    yearSpan.textContent = new Date().getFullYear();
  }

  // (No es de Percy) Formulario de reservas: fecha mínima y validación.
  const reservaForm = document.getElementById('reservaForm');
  if (reservaForm) {
    const fechaInput = document.getElementById('resFecha');
    if (fechaInput) {
      const hoy = new Date().toISOString().split('T')[0];
      fechaInput.min = hoy;
      if (!fechaInput.value) {
        fechaInput.value = hoy;
      }
    }

    reservaForm.addEventListener('submit', function (event) {
      if (!reservaForm.checkValidity()) {
        event.preventDefault();
        event.stopPropagation();
        reservaForm.classList.add('was-validated');
      }
    }, false);
  }

  // ---------- BLOQUE C (PERCY): validación y modal del login ----------
  // C1. Validación del formulario de login en el navegador.
  //     Si falta usuario o clave, bloquea el envío y muestra los mensajes
  //     Si falta usuario o clave, bloquea el envío y marca los campos en rojo (was-validated de Bootstrap).
  const loginForm = document.getElementById('loginForm');
  if (loginForm) {
    loginForm.addEventListener('submit', function (event) {
      if (!loginForm.checkValidity()) {
        event.preventDefault();
        event.stopPropagation();
        loginForm.classList.add('was-validated');
      }
    }, false);
  }

  const loginModalEl = document.getElementById('loginModal');
  const loginErrorAlert = document.getElementById('loginErrorAlert');

  // C2. Si el servidor dejó la alerta de error (cuando Spring Security redirige
  //     a /?error), abre el modal automáticamente para que el usuario vea el
  //     mensaje y pueda intentarlo otra vez.
  if (loginErrorAlert && loginModalEl) {
    const loginModal = new bootstrap.Modal(loginModalEl);
    loginModal.show();
  }

  // C3. Al cerrar el modal se quita la alerta. Así, el mensaje de error no
  //     reaparece si el usuario vuelve a abrir el modal sin volver a fallar.
  if (loginModalEl) {
    loginModalEl.addEventListener('hidden.bs.modal', () => {
            const alerta = document.getElementById('loginErrorAlert');
      if (alerta) {
        alerta.remove();
      }
    });
  }

  // C4. Limpia "?error" de la barra de direcciones después de cargar.
  //     Así, si el usuario recarga la página, no vuelve a aparecer el error.
  if (window.location.search.includes('error')) {
    window.history.replaceState({}, document.title, window.location.pathname);
  }
  // ---------- FIN BLOQUE C (PERCY) ----------

  // (No es de Percy) Modal de confirmación de reserva.
  const confirmacionModalEl = document.getElementById('confirmacionModal');
  if (confirmacionModalEl && confirmacionModalEl.classList.contains('show-on-load')) {
    const confirmModal = new bootstrap.Modal(confirmacionModalEl);
    confirmModal.show();
  }
});

// ============================================================================
// Funciones globales. NO son de Percy: las usan los botones de eliminar
// platos y reservas, y el cambio de estado de reservas (Junior/Franco/yo).
// ============================================================================

window.abrirModalEliminar = function (id, nombre) {
  const nombreEl = document.getElementById('nombrePlatoEliminar');
  const btnEl = document.getElementById('btnConfirmarEliminar');
  const modalEl = document.getElementById('modalEliminarPlato');
  if (nombreEl) {
    nombreEl.textContent = `"${nombre}"`;
  }
  if (btnEl) {
    btnEl.href = `/productos/eliminar/${id}`;
  }
  if (modalEl) {
    const modal = bootstrap.Modal.getOrCreateInstance(modalEl);
    modal.show();
  }
};

window.abrirModalEliminarReserva = function (id, nombre) {
  const nombreEl = document.getElementById('nombreReservaEliminar');
  const btnEl = document.getElementById('btnConfirmarEliminarReserva');
  const modalEl = document.getElementById('modalEliminarReserva');
  if (nombreEl) {
    nombreEl.textContent = `"${nombre}"`;
  }
  if (btnEl) {
    btnEl.href = `/reservas/eliminar/${id}`;
  }
  if (modalEl) {
    const modal = bootstrap.Modal.getOrCreateInstance(modalEl);
    modal.show();
  }
};

// NOTA PARA EL EQUIPO: esta función todavía usa fetch GET. Según el avance 4,
// el cambio de estado debe pasar a POST con CSRF; eso lo hace la parte de
// "Cerrar las operaciones que cambian datos", no la de Percy.
window.actualizarEstadoReserva = function (id, nuevoEstado) {
  fetch(`/reservas/estado/${id}/${nuevoEstado}`)
    .then(response => {
      if (response.ok) {
        const celda = document.getElementById(`estado-reserva-${id}`);
        if (celda) {
          if (nuevoEstado === 'Confirmada') {
            celda.innerHTML = '<span class="badge bg-success"><i class="bi bi-check-circle-fill me-1"></i>Confirmada</span>';
          } else if (nuevoEstado === 'Cancelada') {
            celda.innerHTML = '<span class="badge bg-danger"><i class="bi bi-x-circle-fill me-1"></i>Cancelada</span>';
          } else {
            celda.innerHTML = '<span class="badge bg-warning text-dark"><i class="bi bi-clock-history me-1"></i>Pendiente</span>';
          }
        }
      }
    })
    .catch(err => console.error('Error al actualizar estado:', err));
};
