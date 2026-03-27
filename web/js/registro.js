/**
 * JavaScript para el registro de usuarios del Sistema S.A.C.S
 * Autor: Sistema S.A.C.S
 * Versión: 1.0
 */

// Simulación de usuarios existentes del sistema Java - LIMPIO
const usuariosExistentes = {};

/**
 * Inicializa los eventos de la página
 */
document.addEventListener('DOMContentLoaded', function() {
  // Validación en tiempo real de confirmación de contraseña
  const passwordConfirmed = document.getElementById('passwordConfirmed');
  if (passwordConfirmed) {
    passwordConfirmed.addEventListener('input', validarConfirmacionContrasena);
  }
  
  console.log('=== REGISTRO DE USUARIOS S.A.C.S ===');
  console.log('Sistema de Archivo Centro de Servicios');
  console.log('Usuarios existentes:', Object.keys(usuariosExistentes).length);
});

/**
 * Valida la confirmación de contraseña en tiempo real
 */
function validarConfirmacionContrasena() {
  const password = document.getElementById('password').value;
  const passwordConfirmed = document.getElementById('passwordConfirmed').value;
  const campo = document.getElementById('passwordConfirmed');
  
  if (passwordConfirmed && password !== passwordConfirmed) {
    campo.style.borderColor = '#dc3545';
    campo.style.backgroundColor = '#fff5f5';
  } else if (passwordConfirmed) {
    campo.style.borderColor = '#28a745';
    campo.style.backgroundColor = '#f8fff8';
  } else {
    campo.style.borderColor = '';
    campo.style.backgroundColor = '';
  }
}

/**
 * Guarda un nuevo usuario
 */
function guardarUsuario() {
  const identificacion = document.getElementById('identificacion').value.trim();
  const nombre = document.getElementById('nombre').value.trim();
  const email = document.getElementById('email').value.trim();
  const password = document.getElementById('password').value;
  const passwordConfirmed = document.getElementById('passwordConfirmed').value;
  const perfil = document.getElementById('perfil').value;

  // Validaciones
  if (!validarFormulario(identificacion, nombre, email, password, passwordConfirmed, perfil)) {
    return;
  }

  // Verificar si el usuario ya existe
  if (usuariosExistentes[identificacion]) {
    mostrarMensaje('error', 'Ya existe un usuario con esta identificación');
    return;
  }

  // Verificar si el email ya existe
  const emailExiste = Object.values(usuariosExistentes).some(user => user.email === email);
  if (emailExiste) {
    mostrarMensaje('error', 'Ya existe un usuario con este email');
    return;
  }

  // Simular registro exitoso - GUARDAR TAMBIÉN LA CONTRASEÑA
  usuariosExistentes[identificacion] = { email, nombre, perfil, password };
  
  // SINCRONIZAR CON EL SISTEMA DE LOGIN - SOLUCIÓN DEFINITIVA
  // Guardar en localStorage para persistencia entre páginas
  const usuarioParaLogin = { password, nombre, perfil, email };
  localStorage.setItem(`usuario_${identificacion}`, JSON.stringify(usuarioParaLogin));
  
  // También intentar sincronizar con usuariosSistema si existe
  if (typeof usuariosSistema !== 'undefined') {
    usuariosSistema[identificacion] = usuarioParaLogin;
    console.log('✅ Usuario sincronizado en sistema de login:', usuariosSistema[identificacion]);
  } else {
    console.log('⚠️ usuariosSistema no está disponible, usando localStorage');
  }
  
  console.log('✅ Usuario guardado en localStorage:', usuarioParaLogin);
  
  mostrarMensaje('success', `✓ Usuario registrado exitosamente:<br>
    <strong>ID:</strong> ${identificacion}<br>
    <strong>Nombre:</strong> ${nombre}<br>
    <strong>Email:</strong> ${email}<br>
    <strong>Perfil:</strong> ${perfil}<br><br>
    <em>Redirigiendo al login...</em>`);

  // Limpiar formulario
  document.getElementById('registroForm').reset();
  resetearEstilosCampos();

  // Redirigir al login después de 3 segundos
  setTimeout(() => {
    window.location.href = 'index.html';
  }, 3000);
}

/**
 * Valida todos los campos del formulario
 */
function validarFormulario(identificacion, nombre, email, password, passwordConfirmed, perfil) {
  // Validar identificación
  if (!identificacion || identificacion.length < 6) {
    mostrarMensaje('error', 'La identificación debe tener al menos 6 caracteres');
    return false;
  }

  if (!/^\d+$/.test(identificacion)) {
    mostrarMensaje('error', 'La identificación debe contener solo números');
    return false;
  }

  if (identificacion.length > 20) {
    mostrarMensaje('error', 'La identificación no puede tener más de 20 caracteres');
    return false;
  }

  // Validar nombre
  if (!nombre || nombre.length < 2) {
    mostrarMensaje('error', 'El nombre debe tener al menos 2 caracteres');
    return false;
  }

  if (nombre.length > 100) {
    mostrarMensaje('error', 'El nombre no puede tener más de 100 caracteres');
    return false;
  }

  // Validar email
  if (!email || !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email)) {
    mostrarMensaje('error', 'Ingrese un email válido');
    return false;
  }

  // Validar contraseña
  if (!password || password.length < 6) {
    mostrarMensaje('error', 'La contraseña debe tener al menos 6 caracteres');
    return false;
  }

  if (password.length > 50) {
    mostrarMensaje('error', 'La contraseña no puede tener más de 50 caracteres');
    return false;
  }

  // Validar confirmación de contraseña
  if (password !== passwordConfirmed) {
    mostrarMensaje('error', 'Las contraseñas no coinciden');
    return false;
  }

  // Validar perfil
  if (!perfil) {
    mostrarMensaje('error', 'Debe seleccionar un perfil');
    return false;
  }

  return true;
}

/**
 * Muestra mensajes al usuario
 */
function mostrarMensaje(tipo, texto) {
  const mensaje = document.getElementById('mensajeRegistro');
  mensaje.style.display = 'block';
  
  if (tipo === 'success') {
    mensaje.style.backgroundColor = '#d4edda';
    mensaje.style.color = '#155724';
    mensaje.style.border = '1px solid #c3e6cb';
  } else {
    mensaje.style.backgroundColor = '#f8d7da';
    mensaje.style.color = '#721c24';
    mensaje.style.border = '1px solid #f5c6cb';
  }
  
  mensaje.innerHTML = texto;
  
  // Scroll hacia el mensaje
  mensaje.scrollIntoView({ behavior: 'smooth', block: 'center' });
}

/**
 * Resetea los estilos de los campos
 */
function resetearEstilosCampos() {
  const campos = ['identificacion', 'nombre', 'email', 'password', 'passwordConfirmed'];
  campos.forEach(campo => {
    const elemento = document.getElementById(campo);
    if (elemento) {
      elemento.style.borderColor = '';
      elemento.style.backgroundColor = '';
    }
  });
}

/**
 * Regresa a la página de login
 */
function regresar() {
  if (document.getElementById('registroForm').checkValidity() === false || confirm('¿Está seguro que desea regresar? Se perderán los datos ingresados.')) {
    window.location.href = 'index.html';
  }
}

/**
 * Cierra la aplicación
 */
function salir() {
  if (confirm('¿Está seguro que desea salir del sistema?')) {
    window.close();
  }
}
