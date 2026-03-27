/**
 * JavaScript para la funcionalidad de login del Sistema S.A.C.S
 * Autor: Sistema S.A.C.S
 * Versión: 1.0
 */

// Simulación del sistema Java para demostración
const usuariosSistema = {
  "12345678": { password: "admin123", nombre: "Administrador SACS", perfil: "ADMINISTRADOR", email: "admin@sacs.gov.co" },
  "87654321": { password: "password123", nombre: "María García López", perfil: "USUARIO", email: "maria.garcia@sacs.gov.co" }
};

/**
 * Inicializa los eventos del formulario de login
 */
document.addEventListener('DOMContentLoaded', function() {
  const loginForm = document.getElementById('loginForm');
  if (loginForm) {
    loginForm.addEventListener('submit', handleLogin);
  }
  
  // Log del sistema
  console.log('=== SISTEMA S.A.C.S ===');
  console.log('Sistema de Archivo Centro de Servicios');
  console.log('Rama Judicial de Colombia');
  console.log('Usuarios disponibles:');
  console.log('- ID: 12345678, Contraseña: admin123 (Administrador)');
  console.log('- ID: 87654321, Contraseña: password123 (Usuario)');
  console.log('📊 Estado actual de usuariosSistema:', usuariosSistema);
  
  // Función para limpiar usuarios registrados (solo para desarrollo)
  window.limpiarUsuariosRegistrados = function() {
    for (let i = localStorage.length - 1; i >= 0; i--) {
      const key = localStorage.key(i);
      if (key && key.startsWith('usuario_')) {
        localStorage.removeItem(key);
        console.log('🗑️ Usuario eliminado:', key);
      }
    }
    console.log('✅ Todos los usuarios registrados han sido eliminados');
  };
});

/**
 * Maneja el proceso de autenticación
 * @param {Event} e - Evento del formulario
 */
function handleLogin(e) {
  e.preventDefault();
  
  const usuario = document.getElementById('usuario').value.trim();
  const clave = document.getElementById('clave').value;
  const mensaje = document.getElementById('mensaje');
  
  // Buscar usuario por identificación o email
  let usuarioEncontrado = null;
  
  console.log('🔍 Buscando usuario:', usuario);
  console.log('📊 Usuarios disponibles en memoria:', Object.keys(usuariosSistema));
  
  // PRIMERO: Buscar en usuariosSistema (usuarios de prueba)
  if (usuariosSistema[usuario]) {
    usuarioEncontrado = usuariosSistema[usuario];
    console.log('✅ Usuario encontrado por ID en memoria:', usuarioEncontrado);
  } else {
    // Buscar por email en usuariosSistema
    for (let id in usuariosSistema) {
      console.log(`🔍 Verificando email de ${id}:`, usuariosSistema[id].email);
      if (usuariosSistema[id].email === usuario) {
        usuarioEncontrado = usuariosSistema[id];
        console.log('✅ Usuario encontrado por email en memoria:', usuarioEncontrado);
        break;
      }
    }
  }
  
  // SEGUNDO: Si no se encuentra, buscar en localStorage (usuarios registrados)
  if (!usuarioEncontrado) {
    console.log('🔍 Buscando en localStorage...');
    
    // Buscar por ID en localStorage
    const usuarioLocalStorage = localStorage.getItem(`usuario_${usuario}`);
    if (usuarioLocalStorage) {
      usuarioEncontrado = JSON.parse(usuarioLocalStorage);
      console.log('✅ Usuario encontrado por ID en localStorage:', usuarioEncontrado);
    } else {
      // Buscar por email en localStorage
      for (let i = 0; i < localStorage.length; i++) {
        const key = localStorage.key(i);
        if (key && key.startsWith('usuario_')) {
          const usuarioData = JSON.parse(localStorage.getItem(key));
          console.log(`🔍 Verificando email en localStorage:`, usuarioData.email);
          if (usuarioData.email === usuario) {
            usuarioEncontrado = usuarioData;
            console.log('✅ Usuario encontrado por email en localStorage:', usuarioEncontrado);
            break;
          }
        }
      }
    }
  }
  
  // Verificar autenticación
  if (usuarioEncontrado && usuarioEncontrado.password === clave) {
    mensaje.style.display = 'block';
    mensaje.style.backgroundColor = '#d4edda';
    mensaje.style.color = '#155724';
    mensaje.style.border = '1px solid #c3e6cb';
    mensaje.innerHTML = `✓ Autenticación exitosa: ${usuarioEncontrado.nombre}<br>Perfil: ${usuarioEncontrado.perfil}`;
    
    // Guardar sesión del usuario
    sessionStorage.setItem('usuarioActual', JSON.stringify(usuarioEncontrado));
    
    // Redirigir al panel principal después de 2 segundos
    setTimeout(() => {
      window.location.href = 'bienvenida.html';
    }, 2000);
  } else {
    mensaje.style.display = 'block';
    mensaje.style.backgroundColor = '#f8d7da';
    mensaje.style.color = '#721c24';
    mensaje.style.border = '1px solid #f5c6cb';
    mensaje.innerHTML = '✗ Usuario o contraseña incorrectos<br><small>Puedes usar tu identificación o email</small>';
  }
}

/**
 * Redirige a la página de registro
 */
function irARegistro() {
  window.location.href = 'sistema_de_archivos.html';
}

/**
 * Cierra la aplicación
 */
function salir() {
  if (confirm('¿Está seguro que desea salir del sistema?')) {
    sessionStorage.clear();
    window.close();
  }
}
