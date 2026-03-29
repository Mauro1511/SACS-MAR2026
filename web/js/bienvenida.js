/**
 * Elimina la caja actual y sus procesos
 */
function eliminarCajaActual() {
  if (!cajaActual) {
    alert('No hay caja seleccionada.');
    return;
  }
  if (!cajasDisponibles[cajaActual]) {
    alert('La caja seleccionada no existe.');
    return;
  }
  if (!confirm(`¿Está seguro de eliminar la caja ${cajaActual} y todos sus procesos?`)) {
    return;
  }
  // Eliminar caja y procesos
  delete cajasDisponibles[cajaActual];
  delete procesosPorCaja[cajaActual];
  // Actualizar selector
  const selector = document.getElementById('selectorCaja');
  if (selector) {
    const option = selector.querySelector(`option[value='${cajaActual}']`);
    if (option) selector.removeChild(option);
    // Seleccionar la primera caja disponible
    const firstOption = selector.querySelector('option');
    if (firstOption) {
      selector.value = firstOption.value;
      cajaActual = firstOption.value;
    } else {
      cajaActual = '';
    }
  }
  // Actualizar UI y guardar
  filtrarProcesos();
  actualizarEstadisticas();
  actualizarInfoCajaActual && actualizarInfoCajaActual();
  guardarEstructuras();
  // Actualizar nombre de caja actual
  const nombreCajaElement = document.getElementById('nombreCajaActual');
  if (nombreCajaElement) nombreCajaElement.textContent = cajaActual || 'Ninguna';
  alert('Caja eliminada correctamente.');
}
/**
 * JavaScript para el panel principal del Sistema S.A.C.S
 * Gestión de procesos archivados
 * Autor: Sistema S.A.C.S
 * Versión: 1.0
 */

// Sistema de múltiples cajas
let cajasDisponibles = {
  "2008": { nombre: "Caja 2008", descripcion: "Procesos Penales 2008", clase: "2008", anaquel: "1" },
  "2009": { nombre: "Caja 2009", descripcion: "Procesos Civiles 2009", clase: "2009", anaquel: "1" },
  "2010": { nombre: "Caja 2010", descripcion: "Procesos Generales 2010", clase: "2008", anaquel: "2" }
};

// Procesos organizados por caja
let procesosPorCaja = {
  "2008": [
    { id: 1, numeroInterno: "001", nombreProcesado: "Carlos Gómez", idClase: 1, clase: "2008", idAnaquel: 1, anaquel: "1", estado: "EN_CAJA", fechaArchivo: "2025-01-15", observacion: "Proceso archivado correctamente" },
    { id: 2, numeroInterno: "002", nombreProcesado: "Lucía Pérez", idClase: 1, clase: "2008", idAnaquel: 2, anaquel: "2", estado: "PRESTADO", fechaArchivo: "2025-02-10", observacion: "En préstamo a fiscalía" },
    { id: 4, numeroInterno: "004", nombreProcesado: "Ana María Torres", idClase: 1, clase: "2008", idAnaquel: 1, anaquel: "1", estado: "EN_CAJA", fechaArchivo: "2025-01-20", observacion: "Proceso de prueba del sistema" }
  ],
  "2009": [
    { id: 3, numeroInterno: "003", nombreProcesado: "Juan Rodríguez", idClase: 2, clase: "2009", idAnaquel: 1, anaquel: "1", estado: "EN_CAJA", fechaArchivo: "2025-03-05", observacion: "Proceso civil archivado" }
  ],
  "2010": []
};

// Variables globales
let cajaActual = "2008";
let procesosFiltrados = [...procesosPorCaja[cajaActual]];

// Clases disponibles (persistentes)
let clasesDisponibles = {
  "2008": { codigo: "2008", nombre: "Penas" },
  "2009": { codigo: "2009", nombre: "Civiles" }
};

// Anaqueles disponibles (persistentes)
let anaquelesDisponibles = {
  "1": { numero: "1", nombre: "Anaquel 1" },
  "2": { numero: "2", nombre: "Anaquel 2" }
};

/**
 * Cargar datos al iniciar la página
 */
document.addEventListener('DOMContentLoaded', function() {
  inicializarSistema();
  cargarProcesos();
  actualizarEstadisticas();
  verificarSesion();
  
  // Agregar eventos para cerrar modales al hacer clic fuera
  const modalNueva = document.getElementById('modalNuevaCarpeta');
  const modalEditar = document.getElementById('modalEditarProceso');
  
  if (modalNueva) {
    modalNueva.addEventListener('click', function(event) {
      if (event.target === modalNueva) {
        cerrarModalNuevaCarpeta();
      }
    });
  }
  
  if (modalEditar) {
    modalEditar.addEventListener('click', function(event) {
      if (event.target === modalEditar) {
        cerrarModalEditarProceso();
      }
    });
  }
  
  // Agregar evento para cerrar modales con tecla Escape
  document.addEventListener('keydown', function(event) {
    if (event.key === 'Escape') {
      cerrarModalNuevaCarpeta();
      cerrarModalEditarProceso();
    }
  });
  
  console.log('=== PANEL PRINCIPAL S.A.C.S ===');
  console.log('Sistema de Archivo Centro de Servicios');
  console.log('Procesos cargados:', procesosArchivados.length);
});

/**
 * Verifica si hay una sesión activa
 */
function verificarSesion() {
  const usuario = sessionStorage.getItem('usuarioActual');
  if (!usuario) {
    alert('Sesión expirada. Redirigiendo al login...');
    window.location.href = 'index.html';
  }
}

/**
 * Carga los procesos en la tabla
 */
function cargarProcesos() {
  const tbody = document.getElementById('cuerpoTabla');
  tbody.innerHTML = '';

  procesosFiltrados.forEach(proceso => {
    const row = document.createElement('tr');
    row.innerHTML = `
      <td>${proceso.numeroInterno}</td>
      <td>${proceso.nombreProcesado}</td>
      <td>
        <select onchange="cambiarEstado(${proceso.id}, this.value)">
          <option value="EN_CAJA" ${proceso.estado === 'EN_CAJA' ? 'selected' : ''}>En caja</option>
          <option value="PRESTADO" ${proceso.estado === 'PRESTADO' ? 'selected' : ''}>Prestado</option>
          <option value="PERDIDO" ${proceso.estado === 'PERDIDO' ? 'selected' : ''}>Perdido</option>
          <option value="OTRO" ${proceso.estado === 'OTRO' ? 'selected' : ''}>Otro</option>
        </select>
      </td>
      <td>${proceso.fechaArchivo}</td>
      <td>
        <button onclick="editarProceso(${proceso.id})" style="margin: 2px; padding: 5px 10px; background: #007bff; color: white; border: none; border-radius: 3px; cursor: pointer;">Editar</button>
        <button onclick="eliminarProceso(${proceso.id})" style="margin: 2px; padding: 5px 10px; background: #dc3545; color: white; border: none; border-radius: 3px; cursor: pointer;">Eliminar</button>
      </td>
    `;
    tbody.appendChild(row);
  });
}

/**
 * Actualiza las estadísticas del sistema para la caja actual
 */
function actualizarEstadisticas() {
  const procesosCajaActual = procesosPorCaja[cajaActual] || [];
  const total = procesosCajaActual.length;
  const enCaja = procesosCajaActual.filter(p => p.estado === 'EN_CAJA').length;
  const prestados = procesosCajaActual.filter(p => p.estado === 'PRESTADO').length;

  document.getElementById('totalProcesos').textContent = total;
  document.getElementById('enCaja').textContent = enCaja;
  document.getElementById('prestados').textContent = prestados;
}

/**
 * Filtra procesos (simplificado - solo muestra procesos de la caja actual)
 */
function filtrarProcesos() {
  const procesosCajaActual = procesosPorCaja[cajaActual] || [];
  procesosFiltrados = [...procesosCajaActual];
  cargarProcesos();
}

/**
 * Busca procesos por nombre (solo en la caja actual)
 */
function buscarPorNombre() {
  const busqueda = document.getElementById('busqueda').value.toLowerCase();
  const procesosCajaActual = procesosPorCaja[cajaActual] || [];
  
  if (busqueda === '') {
    procesosFiltrados = [...procesosCajaActual];
  } else {
    procesosFiltrados = procesosCajaActual.filter(proceso => 
      proceso.nombreProcesado.toLowerCase().includes(busqueda)
    );
  }
  
  cargarProcesos();
}

/**
 * Cambia el estado de un proceso (en la caja actual)
 */
function cambiarEstado(id, nuevoEstado) {
  const procesosCajaActual = procesosPorCaja[cajaActual] || [];
  const proceso = procesosCajaActual.find(p => p.id === id);
  if (proceso) {
    proceso.estado = nuevoEstado;
    actualizarEstadisticas();
    guardarEstructuras();
    console.log(`Estado del proceso ${proceso.numeroInterno} cambiado a: ${nuevoEstado} en caja ${cajaActual}`);
  }
}

/**
 * Abre el modal para editar un proceso
 */
function editarProceso(id) {
  // Buscar el proceso en la caja actual
  const procesosCaja = procesosPorCaja[cajaActual] || [];
  const proceso = procesosCaja.find(p => p.id === id);
  if (!proceso) {
    alert('❌ Error: Proceso no encontrado');
    return;
  }
  // Llenar el formulario con los datos del proceso
  document.getElementById('editNumeroInterno').value = proceso.numeroInterno;
  document.getElementById('editNombreProcesado').value = proceso.nombreProcesado;
  document.getElementById('editClaseProceso').value = proceso.idClase;
  document.getElementById('editAnaquelProceso').value = proceso.idAnaquel;
  document.getElementById('editEstadoProceso').value = proceso.estado;
  document.getElementById('editFechaArchivo').value = proceso.fechaArchivo;
  document.getElementById('editObservacionProceso').value = proceso.observacion || '';
  // Guardar el ID del proceso para la actualización
  document.getElementById('formEditarProceso').setAttribute('data-proceso-id', id);
  // Abrir el modal
  const modal = document.getElementById('modalEditarProceso');
  modal.style.display = 'block';
  // Enfocar el primer campo
  document.getElementById('editNombreProcesado').focus();
  console.log('Modal de edición abierto para proceso:', proceso.numeroInterno);
}

/**
 * Cierra el modal de edición
 */
function cerrarModalEditarProceso() {
  const modal = document.getElementById('modalEditarProceso');
  modal.style.display = 'none';
  
  // Limpiar el formulario
  document.getElementById('formEditarProceso').reset();
  document.getElementById('formEditarProceso').removeAttribute('data-proceso-id');
  
  console.log('Modal de edición cerrado');
}

/**
 * Actualiza un proceso existente
 */
function actualizarProceso(event) {
  event.preventDefault();
  
  // Obtener el ID del proceso
  const procesoId = parseInt(document.getElementById('formEditarProceso').getAttribute('data-proceso-id'));
  if (!procesoId) {
    alert('❌ Error: No se pudo identificar el proceso a actualizar');
    return;
  }
  
  // Obtener datos del formulario
  const numeroInterno = document.getElementById('editNumeroInterno').value.trim();
  const nombreProcesado = document.getElementById('editNombreProcesado').value.trim();
  const idClase = parseInt(document.getElementById('editClaseProceso').value);
  const idAnaquel = parseInt(document.getElementById('editAnaquelProceso').value);
  const estado = document.getElementById('editEstadoProceso').value;
  const fechaArchivo = document.getElementById('editFechaArchivo').value;
  const observacion = document.getElementById('editObservacionProceso').value.trim();
  
  // Validaciones
  if (!validarDatosEdicion(numeroInterno, nombreProcesado, idClase, idAnaquel, fechaArchivo)) {
    return;
  }
  
  // Trabajar sobre la caja actual
  let procesosCaja = procesosPorCaja[cajaActual] || [];
  // Verificar que no exista otro proceso con el mismo número interno
  const procesoExistente = procesosCaja.find(p => p.numeroInterno === numeroInterno && p.id !== procesoId);
  if (procesoExistente) {
    alert('❌ Error: Ya existe otro proceso con el número interno ' + numeroInterno);
    return;
  }
  // Encontrar y actualizar el proceso
  const procesoIndex = procesosCaja.findIndex(p => p.id === procesoId);
  if (procesoIndex === -1) {
    alert('❌ Error: Proceso no encontrado para actualizar');
    return;
  }
  // Actualizar los datos del proceso
  const procesoActualizado = {
    ...procesosCaja[procesoIndex],
    numeroInterno: numeroInterno,
    nombreProcesado: nombreProcesado,
    idClase: idClase,
    clase: idClase === 1 ? '2008' : '2009',
    idAnaquel: idAnaquel,
    anaquel: idAnaquel.toString(),
    estado: estado,
    fechaArchivo: fechaArchivo,
    observacion: observacion || 'Proceso actualizado desde el sistema web'
  };
  // Reemplazar el proceso en la lista de la caja actual
  procesosCaja[procesoIndex] = procesoActualizado;
  procesosPorCaja[cajaActual] = procesosCaja;
  // Actualizar la vista
  filtrarProcesos();
  actualizarEstadisticas();
  // Guardar cambios en localStorage
  guardarEstructuras();
  // Cerrar modal
  cerrarModalEditarProceso();
  
  // Mostrar mensaje de éxito
  mostrarMensajeExito(`✅ Proceso actualizado exitosamente:\n\n` +
    `📁 Número: ${numeroInterno}\n` +
    `👤 Procesado: ${nombreProcesado}\n` +
    `📂 Clase: ${procesoActualizado.clase}\n` +
    `🗂️ Anaquel: ${procesoActualizado.anaquel}\n` +
    `📊 Estado: ${obtenerDescripcionEstado(estado)}`);
  
  console.log('Proceso actualizado:', procesoActualizado);
}

/**
 * Valida los datos de edición
 */
function validarDatosEdicion(numeroInterno, nombreProcesado, idClase, idAnaquel, fechaArchivo) {
  // Validar número interno
  if (!numeroInterno || numeroInterno.length < 3) {
    alert('❌ Error: El número interno debe tener al menos 3 caracteres');
    return false;
  }
  // Se permite cualquier combinación de caracteres en número interno
  
  // Validar nombre del procesado
  if (!nombreProcesado || nombreProcesado.length < 2) {
    alert('❌ Error: El nombre del procesado debe tener al menos 2 caracteres');
    return false;
  }
  
  if (nombreProcesado.length > 100) {
    alert('❌ Error: El nombre del procesado no puede tener más de 100 caracteres');
    return false;
  }
  
  // Validar clase
  if (!idClase || (idClase !== 1 && idClase !== 2)) {
    alert('❌ Error: Debe seleccionar una clase de archivo válida');
    return false;
  }
  
  // Validar anaquel
  if (!idAnaquel || idAnaquel < 1 || idAnaquel > 4) {
    alert('❌ Error: Debe seleccionar un anaquel válido (1-4)');
    return false;
  }
  
  // Validar fecha
  if (!fechaArchivo) {
    alert('❌ Error: Debe seleccionar una fecha de archivo');
    return false;
  }
  
  // Validar que la fecha no sea futura
  const fechaActual = new Date().toISOString().split('T')[0];
  if (fechaArchivo > fechaActual) {
    alert('❌ Error: La fecha de archivo no puede ser futura');
    return false;
  }
  
  return true;
}

/**
 * Elimina un proceso
 */
function eliminarProceso(id) {
  // Buscar el proceso en la caja actual
  let procesosCaja = procesosPorCaja[cajaActual] || [];
  const proceso = procesosCaja.find(p => p.id === id);
  if (proceso && confirm(`¿Está seguro de eliminar el proceso ${proceso.numeroInterno}?`)) {
    // Eliminar el proceso de la caja actual
    procesosPorCaja[cajaActual] = procesosCaja.filter(p => p.id !== id);
    filtrarProcesos();
    actualizarEstadisticas();
    guardarEstructuras();
    console.log(`Proceso ${proceso.numeroInterno} eliminado`);
  }
}

/**
 * Funciones del menú principal
 */
function abrirModalNuevaCarpeta() {
  const modal = document.getElementById('modalNuevaCarpeta');
  modal.style.display = 'block';
  
  // Limpiar formulario
  document.getElementById('formNuevaCarpeta').reset();
  
  // Generar número interno automático
  const siguienteNumero = generarSiguienteNumeroInterno();
  document.getElementById('numeroInterno').value = siguienteNumero;
  
  // Enfocar el primer campo
  document.getElementById('nombreProcesado').focus();
  
  console.log('Modal de nueva carpeta abierto');
}

function cerrarModalNuevaCarpeta() {
  const modal = document.getElementById('modalNuevaCarpeta');
  modal.style.display = 'none';
  console.log('Modal de nueva carpeta cerrado');
}

function generarSiguienteNumeroInterno() {
  // Encontrar el número más alto en los procesos existentes
  let maxNumero = 0;
  procesosArchivados.forEach(proceso => {
    const numero = parseInt(proceso.numeroInterno);
    if (numero > maxNumero) {
      maxNumero = numero;
    }
  });
  
  // Retornar el siguiente número con formato de 3 dígitos
  return String(maxNumero + 1).padStart(3, '0');
}

function crearNuevaCarpeta(event) {
  event.preventDefault();
  
  // Obtener datos del formulario
  const numeroInterno = document.getElementById('numeroInterno').value.trim();
  const nombreProcesado = document.getElementById('nombreProcesado').value.trim();
  const estado = document.getElementById('estadoProceso').value;
  const observacion = document.getElementById('observacionProceso').value.trim();
  
  // Validaciones
  if (!validarDatosNuevaCarpeta(numeroInterno, nombreProcesado)) {
    return;
  }
  
  // Verificar que no exista un proceso con el mismo número interno en la caja actual
  const procesosCajaActual = procesosPorCaja[cajaActual] || [];
  const procesoExistente = procesosCajaActual.find(p => p.numeroInterno === numeroInterno);
  if (procesoExistente) {
    alert('❌ Error: Ya existe un proceso con el número interno ' + numeroInterno + ' en la caja ' + cajaActual);
    return;
  }
  
  // Crear nuevo proceso
  const nuevoProceso = {
    id: Date.now(), // ID temporal único
    numeroInterno: numeroInterno,
    nombreProcesado: nombreProcesado,
    idClase: undefined,
    clase: (cajasDisponibles[cajaActual]?.clase) || '',
    idAnaquel: undefined,
    anaquel: (cajasDisponibles[cajaActual]?.anaquel) || '',
    estado: estado,
    fechaArchivo: new Date().toISOString().split('T')[0],
    observacion: observacion || `Proceso creado desde el sistema web en caja ${cajaActual}`
  };
  
  // Agregar a la lista de procesos de la caja actual
  procesosPorCaja[cajaActual].unshift(nuevoProceso); // Agregar al inicio
  guardarEstructuras();
  
  // Actualizar la vista
  filtrarProcesos();
  actualizarEstadisticas();
  
  // Cerrar modal
  cerrarModalNuevaCarpeta();
  
  // Mostrar mensaje de éxito
  mostrarMensajeExito(`✅ Proceso creado exitosamente:\n\n` +
    `📁 Número: ${numeroInterno}\n` +
    `👤 Procesado: ${nombreProcesado}\n` +
    `📂 Clase: ${nuevoProceso.clase}\n` +
    `🗂️ Anaquel: ${nuevoProceso.anaquel}\n` +
    `📊 Estado: ${obtenerDescripcionEstado(estado)}`);
  
  console.log('Nuevo proceso creado:', nuevoProceso);
}

function validarDatosNuevaCarpeta(numeroInterno, nombreProcesado) {
  // Validar número interno
  if (!numeroInterno || numeroInterno.length < 3) {
    alert('❌ Error: El número interno debe tener al menos 3 caracteres');
    return false;
  }
  
  if (!/^[0-9-]+$/.test(numeroInterno)) {
    alert('❌ Error: El número interno solo puede contener números y guiones (ej: 2008-150)');
    return false;
  }
  
  // Validar nombre del procesado
  if (!nombreProcesado || nombreProcesado.length < 2) {
    alert('❌ Error: El nombre del procesado debe tener al menos 2 caracteres');
    return false;
  }
  
  if (nombreProcesado.length > 100) {
    alert('❌ Error: El nombre del procesado no puede tener más de 100 caracteres');
    return false;
  }
  
  return true;
}

function obtenerDescripcionEstado(estado) {
  const estados = {
    'EN_CAJA': 'En caja',
    'PRESTADO': 'Prestado',
    'PERDIDO': 'Perdido',
    'OTRO': 'Otro'
  };
  return estados[estado] || estado;
}

function mostrarMensajeExito(mensaje) {
  // Crear elemento de mensaje temporal
  const mensajeDiv = document.createElement('div');
  mensajeDiv.style.cssText = `
    position: fixed;
    top: 20px;
    right: 20px;
    background-color: #003366;
    color: white;
    padding: 20px;
    border: 2px solid #0055aa;
    border-radius: 4px;
    box-shadow: 0 4px 20px rgba(0, 51, 102, 0.4);
    z-index: 2000;
    max-width: 400px;
    font-size: 14px;
    line-height: 1.4;
    white-space: pre-line;
    animation: slideInRight 0.5s ease-out;
    font-family: Arial, sans-serif;
    font-weight: bold;
  `;
  
  mensajeDiv.innerHTML = mensaje;
  document.body.appendChild(mensajeDiv);
  
  // Remover después de 5 segundos
  setTimeout(() => {
    mensajeDiv.style.animation = 'slideOutRight 0.5s ease-in';
    setTimeout(() => {
      if (mensajeDiv.parentNode) {
        mensajeDiv.parentNode.removeChild(mensajeDiv);
      }
    }, 500);
  }, 5000);
}

// Función legacy para compatibilidad
function nuevaCarpeta() {
  abrirModalNuevaCarpeta();
}

function buscarProcesos() {
  const busqueda = prompt('Ingrese el nombre o número del proceso a buscar:');
  if (busqueda) {
    document.getElementById('busqueda').value = busqueda;
    buscarPorNombre();
  }
}

function guardarCarpeta() {
  alert('Función: Guardar carpeta\n\nEsta función permitiría:\n- Guardar cambios realizados\n- Actualizar estados\n- Registrar modificaciones');
}

function imprimirReporte() {
  alert('Función: Imprimir reporte\n\nGenerando reporte de procesos archivados...');
  window.print();
}

function salir() {
  if (confirm('¿Está seguro que desea salir del sistema?')) {
    sessionStorage.clear();
    window.location.href = 'index.html';
  }
}

// ==================== SISTEMA DE MÚLTIPLES CAJAS ====================

/**
 * Inicializa el sistema de cajas
 */
function inicializarSistema() {
  // Cargar estructuras persistentes
  const cajasLS = localStorage.getItem('cajasDisponibles');
  if (cajasLS) {
    try { cajasDisponibles = JSON.parse(cajasLS) || cajasDisponibles; } catch {}
  }
  const procesosLS = localStorage.getItem('procesosPorCaja');
  if (procesosLS) {
    try { procesosPorCaja = JSON.parse(procesosLS) || procesosPorCaja; } catch {}
  }
  // Cargar caja actual desde localStorage
  const cajaGuardada = localStorage.getItem('cajaActual');
  if (cajaGuardada && cajasDisponibles[cajaGuardada]) {
    cajaActual = cajaGuardada;
  }
  
  // Actualizar interfaz
  actualizarInterfazCaja();
  actualizarSelectorCajas();
  
  console.log('📦 Sistema de cajas inicializado. Caja actual:', cajaActual);
}

/**
 * Actualiza la interfaz para mostrar la caja actual
 */
function actualizarInterfazCaja() {
  const nombreCajaElement = document.getElementById('nombreCajaActual');
  if (nombreCajaElement && cajasDisponibles[cajaActual]) {
    nombreCajaElement.textContent = cajasDisponibles[cajaActual].nombre;
  } else if (nombreCajaElement) {
    nombreCajaElement.textContent = cajaActual;
  }
  
  // Actualizar información de clase y anaquel de la caja actual
  actualizarInfoCajaActual();
  
  // Actualizar procesos filtrados para la caja actual
  procesosFiltrados = [...procesosPorCaja[cajaActual]];
  
  // Guardar caja actual en localStorage
  localStorage.setItem('cajaActual', cajaActual);
}

function guardarEstructuras() {
  localStorage.setItem('cajasDisponibles', JSON.stringify(cajasDisponibles));
  localStorage.setItem('procesosPorCaja', JSON.stringify(procesosPorCaja));
}

/**
 * Actualiza la información de clase y anaquel de la caja actual
 */
function actualizarInfoCajaActual() {
  const claseElement = document.getElementById('claseCajaActual');
  const anaquelElement = document.getElementById('anaquelCajaActual');
  
  if (claseElement && anaquelElement && cajasDisponibles[cajaActual]) {
    const caja = cajasDisponibles[cajaActual];
    
    // Mostrar clase de la caja
    if (caja.clase && clasesDisponibles[caja.clase]) {
      claseElement.textContent = `${caja.clase} - ${clasesDisponibles[caja.clase].nombre}`;
    } else {
      claseElement.textContent = 'No asignada';
    }
    
    // Mostrar anaquel de la caja
    if (caja.anaquel && anaquelesDisponibles[caja.anaquel]) {
      anaquelElement.textContent = anaquelesDisponibles[caja.anaquel].nombre;
    } else {
      anaquelElement.textContent = 'No asignado';
    }
  }
}

/**
 * Actualiza el selector de cajas con las cajas disponibles
 */
function actualizarSelectorCajas() {
  const selector = document.getElementById('selectorCaja');
  if (!selector) return;
  
  // Limpiar opciones existentes
  selector.innerHTML = '';
  
  // Agregar cajas disponibles
  Object.keys(cajasDisponibles).forEach(codigoCaja => {
    const caja = cajasDisponibles[codigoCaja];
    const option = document.createElement('option');
    option.value = codigoCaja;
    option.textContent = `📦 ${caja.nombre} - ${caja.descripcion}`;
    if (codigoCaja === cajaActual) {
      option.selected = true;
    }
    selector.appendChild(option);
  });
}

/**
 * Cambia la caja actual
 */
function cambiarCaja() {
  const selector = document.getElementById('selectorCaja');
  const nuevaCaja = selector.value;
  
  if (nuevaCaja && nuevaCaja !== cajaActual) {
    cajaActual = nuevaCaja;
    actualizarInterfazCaja();
    cargarProcesos();
    actualizarEstadisticas();
    resultadosBusqueda = [];
    indiceResultadoActual = -1;
    // Actualizar nombre de la caja actual en el encabezado
    const nombreCajaElement = document.getElementById('nombreCajaActual');
    if (nombreCajaElement && cajasDisponibles[cajaActual]) {
      nombreCajaElement.textContent = cajasDisponibles[cajaActual].nombre;
    }
    console.log('📦 Caja cambiada a:', cajaActual);
    mostrarMensajeExito(`✅ Cambiado a ${cajasDisponibles[cajaActual].nombre}`);
  }
}

/**
 * Abre el modal para crear una nueva caja
 */
function abrirModalNuevaCaja() {
  const modal = document.getElementById('modalNuevaCaja');
  if (modal) {
    modal.style.display = 'block';
    
    // Limpiar formulario
    document.getElementById('formNuevaCaja').reset();
    
    // Actualizar dropdowns
    actualizarDropdownsCaja();
    
    // Enfocar el primer campo
    document.getElementById('codigoCaja').focus();
    
    console.log('📦 Modal de nueva caja abierto');
  }
}

/**
 * Cierra el modal de nueva caja
 */
function cerrarModalNuevaCaja() {
  const modal = document.getElementById('modalNuevaCaja');
  if (modal) {
    modal.style.display = 'none';
    console.log('📦 Modal de nueva caja cerrado');
  }
}

/**
 * Crea una nueva caja
 */
function crearNuevaCaja(event) {
  event.preventDefault();
  
  const codigoCaja = document.getElementById('codigoCaja').value.trim();
  const claseCaja = document.getElementById('claseCaja').value;
  const anaquelCaja = document.getElementById('anaquelCaja').value;
  
  // Validaciones
  if (!codigoCaja) {
    alert('❌ Error: El código de la caja es obligatorio');
    return;
  }
  
  if (!claseCaja) {
    alert('❌ Error: Debe seleccionar una clase');
    return;
  }
  
  if (!anaquelCaja) {
    alert('❌ Error: Debe seleccionar un anaquel');
    return;
  }
  
  if (!/^\d+$/.test(codigoCaja)) {
    alert('❌ Error: El código de la caja debe contener solo números');
    return;
  }
  
  if (cajasDisponibles[codigoCaja]) {
    alert('❌ Error: Ya existe una caja con el código ' + codigoCaja);
    return;
  }
  
  // Crear nueva caja
  cajasDisponibles[codigoCaja] = {
    nombre: `Caja ${codigoCaja}`,
    descripcion: `Procesos ${codigoCaja}`,
    clase: claseCaja,
    anaquel: anaquelCaja
  };
  
  // Inicializar array de procesos para la nueva caja
  procesosPorCaja[codigoCaja] = [];
  guardarEstructuras();
  
  // Actualizar interfaz
  actualizarSelectorCajas();
  
  // Cerrar modal
  cerrarModalNuevaCaja();
  
  // Mostrar mensaje de éxito
  mostrarMensajeExito(`✅ Nueva caja creada exitosamente:\n\n` +
    `📦 Código: ${codigoCaja}\n` +
    `📂 Clase: ${clasesDisponibles[claseCaja].nombre}\n` +
    `🗂️ Anaquel: ${anaquelesDisponibles[anaquelCaja].nombre}`);
  
  console.log('📦 Nueva caja creada:', codigoCaja, cajasDisponibles[codigoCaja]);
}

// ==================== BÚSQUEDA GLOBAL ====================
let resultadosBusqueda = [];
let indiceResultadoActual = -1;

function buscarGlobal() {
  const termino = (document.getElementById('busqueda')?.value || '').trim().toLowerCase();
  resultadosBusqueda = [];
  indiceResultadoActual = -1;
  if (!termino) {
    alert('Ingrese un término para buscar');
    return;
  }
  Object.keys(procesosPorCaja).forEach(codCaja => {
    const lista = procesosPorCaja[codCaja] || [];
    lista.forEach((p, idx) => {
      if ((p.nombreProcesado || '').toLowerCase().includes(termino) || (p.numeroInterno || '').toLowerCase().includes(termino)) {
        resultadosBusqueda.push({ caja: codCaja, index: idx });
      }
    });
  });
  if (resultadosBusqueda.length === 0) {
    alert('No se encontraron coincidencias');
    return;
  }
  indiceResultadoActual = 0;
  irAResultadoActual();
  mostrarMensajeExito(`🔎 ${resultadosBusqueda.length} coincidencia(s). Mostrando 1.`);
}

function buscarSiguiente() {
  if (!resultadosBusqueda.length) {
    buscarGlobal();
    return;
  }
  indiceResultadoActual = (indiceResultadoActual + 1) % resultadosBusqueda.length;
  irAResultadoActual();
  mostrarMensajeExito(`🔎 Mostrando ${indiceResultadoActual + 1} de ${resultadosBusqueda.length}.`);
}

function irAResultadoActual() {
  const res = resultadosBusqueda[indiceResultadoActual];
  if (!res) return;
  if (cajaActual !== res.caja) {
    cajaActual = res.caja;
    actualizarInterfazCaja();
  }
  procesosFiltrados = [...(procesosPorCaja[cajaActual] || [])];
  cargarProcesos();
  actualizarEstadisticas();
}

// ==================== BUSCADOR DE CAJAS ====================

/**
 * Abre el modal para buscar una caja
 */
function abrirModalBuscarCaja() {
  const modal = document.getElementById('modalBuscarCaja');
  if (modal) {
    modal.style.display = 'block';
    
    // Limpiar formulario
    document.getElementById('formBuscarCaja').reset();
    
    // Actualizar dropdown de clases
    actualizarDropdownBuscarCaja();
    
    // Enfocar el primer campo
    document.getElementById('numeroBuscarCaja').focus();
    
    console.log('🔍 Modal de buscar caja abierto');
  }
}

/**
 * Cierra el modal de buscar caja
 */
function cerrarModalBuscarCaja() {
  const modal = document.getElementById('modalBuscarCaja');
  if (modal) {
    modal.style.display = 'none';
    console.log('🔍 Modal de buscar caja cerrado');
  }
}

/**
 * Actualiza el dropdown de clases para buscar caja
 */
function actualizarDropdownBuscarCaja() {
  const selectClase = document.getElementById('claseBuscarCaja');
  if (!selectClase) return;
  
  selectClase.innerHTML = '<option value="">Seleccione una clase</option>';
  Object.values(clasesDisponibles).forEach(clase => {
    const option = document.createElement('option');
    option.value = clase.codigo;
    option.textContent = `${clase.codigo} - ${clase.nombre}`;
    selectClase.appendChild(option);
  });
}

/**
 * Busca una caja específica
 */
function buscarCaja(event) {
  event.preventDefault();
  
  const numeroCaja = document.getElementById('numeroBuscarCaja').value.trim();
  const claseCaja = document.getElementById('claseBuscarCaja').value;
  
  // Validaciones
  if (!numeroCaja) {
    alert('❌ Error: El número de la caja es obligatorio');
    return;
  }
  
  if (!claseCaja) {
    alert('❌ Error: Debe seleccionar una clase');
    return;
  }
  
  // Buscar la caja
  const cajaEncontrada = Object.keys(cajasDisponibles).find(codigoCaja => {
    const caja = cajasDisponibles[codigoCaja];
    return codigoCaja === numeroCaja && caja.clase === claseCaja;
  });
  
  if (cajaEncontrada) {
    // Cambiar a la caja encontrada
    cajaActual = cajaEncontrada;
    actualizarInterfazCaja();
    cargarProcesos();
    actualizarEstadisticas();
    
    // Cerrar modal
    cerrarModalBuscarCaja();
    
    // Mostrar mensaje de éxito
    mostrarMensajeExito(`✅ Caja encontrada y seleccionada:\n\n` +
      `📦 Caja: ${cajaEncontrada}\n` +
      `📂 Clase: ${clasesDisponibles[claseCaja].nombre}\n` +
      `🗂️ Anaquel: ${anaquelesDisponibles[cajasDisponibles[cajaEncontrada].anaquel]?.nombre || 'No asignado'}`);
    
    console.log('🔍 Caja encontrada:', cajaEncontrada, cajasDisponibles[cajaEncontrada]);
  } else {
    alert(`❌ No se encontró una caja con:\n\n` +
      `📦 Número: ${numeroCaja}\n` +
      `📂 Clase: ${clasesDisponibles[claseCaja]?.nombre}\n\n` +
      `Verifique los datos e intente nuevamente.`);
  }
}

// ==================== PANEL DE ADMINISTRACIÓN ====================

/**
 * Abre el panel lateral de administración
 */
function abrirPanelAdministracion() {
  const panel = document.getElementById('panelAdministracion');
  const overlay = document.getElementById('overlayPanel');
  
  if (panel && overlay) {
    panel.classList.add('abierto');
    overlay.classList.add('activo');
    
    // Cargar datos de administración
    cargarDatosAdministracion();
    
    console.log('⚙️ Panel de administración abierto');
  }
}

/**
 * Cierra el panel lateral de administración
 */
function cerrarPanelAdministracion() {
  const panel = document.getElementById('panelAdministracion');
  const overlay = document.getElementById('overlayPanel');
  
  if (panel && overlay) {
    panel.classList.remove('abierto');
    overlay.classList.remove('activo');
    
    console.log('⚙️ Panel de administración cerrado');
  }
}

/**
 * Carga datos de administración desde localStorage
 */
function cargarDatosAdministracion() {
  // Cargar clases
  const clasesGuardadas = localStorage.getItem('clasesDisponibles');
  if (clasesGuardadas) {
    clasesDisponibles = JSON.parse(clasesGuardadas);
  }
  
  // Cargar anaqueles
  const anaquelesGuardados = localStorage.getItem('anaquelesDisponibles');
  if (anaquelesGuardados) {
    anaquelesDisponibles = JSON.parse(anaquelesGuardados);
  }
  
  // Actualizar listas
  cargarListaClases();
  cargarListaAnaqueles();
  actualizarDropdownsCaja();
}

/**
 * Guarda datos de administración en localStorage
 */
function guardarDatosAdministracion() {
  localStorage.setItem('clasesDisponibles', JSON.stringify(clasesDisponibles));
  localStorage.setItem('anaquelesDisponibles', JSON.stringify(anaquelesDisponibles));
}

/**
 * Carga la lista de clases en el panel
 */
function cargarListaClases() {
  const listaClases = document.getElementById('listaClases');
  if (!listaClases) return;
  
  listaClases.innerHTML = '';
  
  Object.values(clasesDisponibles).forEach(clase => {
    const elementoClase = document.createElement('div');
    elementoClase.className = 'item-admin';
    elementoClase.innerHTML = `
      <div class="item-info">
        <span class="item-codigo">${clase.codigo}</span>
        <span class="item-nombre">${clase.nombre}</span>
      </div>
      <button onclick="eliminarClase('${clase.codigo}')" class="btn-eliminar">🗑️</button>
    `;
    listaClases.appendChild(elementoClase);
  });
}

/**
 * Carga la lista de anaqueles en el panel
 */
function cargarListaAnaqueles() {
  const listaAnaqueles = document.getElementById('listaAnaqueles');
  if (!listaAnaqueles) return;
  
  listaAnaqueles.innerHTML = '';
  
  Object.values(anaquelesDisponibles).forEach(anaquel => {
    const elementoAnaquel = document.createElement('div');
    elementoAnaquel.className = 'item-admin';
    elementoAnaquel.innerHTML = `
      <div class="item-info">
        <span class="item-codigo">${anaquel.numero}</span>
        <span class="item-nombre">${anaquel.nombre}</span>
      </div>
      <button onclick="eliminarAnaquel('${anaquel.numero}')" class="btn-eliminar">🗑️</button>
    `;
    listaAnaqueles.appendChild(elementoAnaquel);
  });
}

// ==================== GESTIÓN DE CLASES ====================

/**
 * Abre el modal para crear una nueva clase
 */
function abrirModalNuevaClase() {
  const modal = document.getElementById('modalNuevaClase');
  if (modal) {
    modal.style.display = 'block';
    document.getElementById('formNuevaClase').reset();
    document.getElementById('nombreClase').focus();
    console.log('📂 Modal de nueva clase abierto');
  }
}

/**
 * Cierra el modal de nueva clase
 */
function cerrarModalNuevaClase() {
  const modal = document.getElementById('modalNuevaClase');
  if (modal) {
    modal.style.display = 'none';
    console.log('📂 Modal de nueva clase cerrado');
  }
}

/**
 * Crea una nueva clase
 */
function crearNuevaClase(event) {
  event.preventDefault();
  
  const nombreClase = document.getElementById('nombreClase').value.trim();
  
  // Validaciones
  if (!nombreClase) {
    alert('❌ Error: El nombre de la clase es obligatorio');
    return;
  }
  
  // Generar código automáticamente (siguiente número disponible)
  let codigoClase = Object.keys(clasesDisponibles).length > 0 ? 
    Math.max(...Object.keys(clasesDisponibles).map(Number)) + 1 : 1;
  
  // Asegurar que el código sea único
  while (clasesDisponibles[codigoClase.toString()]) {
    codigoClase++;
  }
  
  // Crear nueva clase
  clasesDisponibles[codigoClase.toString()] = {
    codigo: codigoClase.toString(),
    nombre: nombreClase
  };
  
  // Guardar y actualizar interfaz
  guardarDatosAdministracion();
  cargarListaClases();
  actualizarDropdownsCaja();
  cerrarModalNuevaClase();
  
  // Mostrar mensaje de éxito
  mostrarMensajeExito(`✅ Nueva clase creada exitosamente:\n\n` +
    `📂 Código: ${codigoClase}\n` +
    `📝 Nombre: ${nombreClase}`);
  
  console.log('📂 Nueva clase creada:', codigoClase, clasesDisponibles[codigoClase.toString()]);
}

/**
 * Elimina una clase
 */
function eliminarClase(codigoClase) {
  if (confirm(`¿Está seguro de eliminar la clase ${codigoClase} - ${clasesDisponibles[codigoClase].nombre}?`)) {
    delete clasesDisponibles[codigoClase];
    guardarDatosAdministracion();
    cargarListaClases();
    actualizarDropdownsCaja();
    
    mostrarMensajeExito(`✅ Clase ${codigoClase} eliminada exitosamente`);
    console.log('📂 Clase eliminada:', codigoClase);
  }
}

// ==================== GESTIÓN DE ANAQUELES ====================

/**
 * Abre el modal para crear un nuevo anaquel
 */
function abrirModalNuevoAnaquel() {
  const modal = document.getElementById('modalNuevoAnaquel');
  if (modal) {
    modal.style.display = 'block';
    document.getElementById('formNuevoAnaquel').reset();
    document.getElementById('numeroAnaquel').focus();
    console.log('🗂️ Modal de nuevo anaquel abierto');
  }
}

/**
 * Cierra el modal de nuevo anaquel
 */
function cerrarModalNuevoAnaquel() {
  const modal = document.getElementById('modalNuevoAnaquel');
  if (modal) {
    modal.style.display = 'none';
    console.log('🗂️ Modal de nuevo anaquel cerrado');
  }
}

/**
 * Crea un nuevo anaquel
 */
function crearNuevoAnaquel(event) {
  event.preventDefault();
  
  const numeroAnaquel = document.getElementById('numeroAnaquel').value.trim();
  
  // Validaciones
  if (!numeroAnaquel) {
    alert('❌ Error: El número del anaquel es obligatorio');
    return;
  }
  
  if (!/^\d+$/.test(numeroAnaquel)) {
    alert('❌ Error: El número del anaquel debe contener solo números');
    return;
  }
  
  if (anaquelesDisponibles[numeroAnaquel]) {
    alert('❌ Error: Ya existe un anaquel con el número ' + numeroAnaquel);
    return;
  }
  
  // Crear nuevo anaquel
  anaquelesDisponibles[numeroAnaquel] = {
    numero: numeroAnaquel,
    nombre: `Anaquel ${numeroAnaquel}`
  };
  
  // Guardar y actualizar interfaz
  guardarDatosAdministracion();
  cargarListaAnaqueles();
  actualizarDropdownsCaja();
  cerrarModalNuevoAnaquel();
  
  // Mostrar mensaje de éxito
  mostrarMensajeExito(`✅ Nuevo anaquel creado exitosamente:\n\n` +
    `🗂️ Número: ${numeroAnaquel}\n` +
    `📝 Nombre: Anaquel ${numeroAnaquel}`);
  
  console.log('🗂️ Nuevo anaquel creado:', numeroAnaquel, anaquelesDisponibles[numeroAnaquel]);
}

/**
 * Elimina un anaquel
 */
function eliminarAnaquel(numeroAnaquel) {
  if (confirm(`¿Está seguro de eliminar el ${anaquelesDisponibles[numeroAnaquel].nombre}?`)) {
    delete anaquelesDisponibles[numeroAnaquel];
    guardarDatosAdministracion();
    cargarListaAnaqueles();
    actualizarDropdownsCaja();
    
    mostrarMensajeExito(`✅ Anaquel ${numeroAnaquel} eliminado exitosamente`);
    console.log('🗂️ Anaquel eliminado:', numeroAnaquel);
  }
}

/**
 * Actualiza los dropdowns del modal de nueva caja
 */
function actualizarDropdownsCaja() {
  const selectClase = document.getElementById('claseCaja');
  const selectAnaquel = document.getElementById('anaquelCaja');
  
  if (selectClase) {
    selectClase.innerHTML = '<option value="">Seleccione una clase</option>';
    Object.values(clasesDisponibles).forEach(clase => {
      const option = document.createElement('option');
      option.value = clase.codigo;
      option.textContent = `${clase.codigo} - ${clase.nombre}`;
      selectClase.appendChild(option);
    });
  }
  
  if (selectAnaquel) {
    selectAnaquel.innerHTML = '<option value="">Seleccione un anaquel</option>';
    Object.values(anaquelesDisponibles).forEach(anaquel => {
      const option = document.createElement('option');
      option.value = anaquel.numero;
      option.textContent = anaquel.nombre;
      selectAnaquel.appendChild(option);
    });
  }
}
