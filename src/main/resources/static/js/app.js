// Lógica de la interfaz. Las restricciones por rol de aquí solo ocultan botones;
// el backend vuelve a comprobar cada operación.

const ESTADOS = ['ABIERTA', 'EN_PROCESO', 'RESUELTA'];
const ROLES = ['ROLE_USER', 'ROLE_TECNICO', 'ROLE_ADMIN'];
const $ = (id) => document.getElementById(id);

function mostrar(texto, tipo = 'ok') {
  const m = $('mensaje');
  m.textContent = texto;
  m.className = tipo;
  m.hidden = false;
}
const mostrarError = (e) => mostrar(e.message || 'Error inesperado', 'error');

// Evita inyectar HTML con datos de la API
function esc(t) {
  const d = document.createElement('div');
  d.textContent = t == null ? '' : String(t);
  return d.innerHTML;
}

const roles = () => (leerToken() || {}).roles || [];
const esAdmin = () => roles().includes('ROLE_ADMIN');
const esTecnico = () => roles().includes('ROLE_TECNICO') || esAdmin();

// ---------- Sesión ----------
function actualizarVista() {
  const hayToken = !!getToken();
  const datos = leerToken();
  // Token caducado: se descarta
  if (hayToken && (!datos || (datos.exp && datos.exp * 1000 < Date.now()))) {
    clearToken();
    return actualizarVista();
  }
  $('auth').hidden = hayToken;
  $('app').hidden = !hayToken;
  $('sesion').hidden = !hayToken;
  $('admin').hidden = !esAdmin();
  if (hayToken) {
    $('usuario-info').textContent = (datos.nombre || datos.sub) + ' (' + roles().map(r => r.replace('ROLE_', '')).join(', ') + ')';
    $('titulo-listado').textContent = esTecnico() ? 'Todas las incidencias' : 'Mis incidencias';
    cargarIncidencias();
    if (esAdmin()) cargarUsuarios();
  }
}

$('form-login').addEventListener('submit', async (ev) => {
  ev.preventDefault();
  const f = new FormData(ev.target);
  try {
    const r = await Api.login(f.get('email'), f.get('password'));
    setToken(r.token);
    $('mensaje').hidden = true;
    ev.target.reset();
    actualizarVista();
  } catch (e) { mostrarError(e); }
});

$('form-registro').addEventListener('submit', async (ev) => {
  ev.preventDefault();
  const f = Object.fromEntries(new FormData(ev.target));
  try {
    await Api.registro(f);
    mostrar('Cuenta creada. Ya puedes iniciar sesión.');
    ev.target.reset();
  } catch (e) { mostrarError(e); }
});

$('btn-logout').addEventListener('click', () => {
  clearToken();
  $('mensaje').hidden = true;
  actualizarVista();
});

// ---------- Incidencias ----------
function filaIncidencia(i) {
  const estados = esTecnico()
    ? `<select data-accion="estado" data-id="${i.id}">${ESTADOS.map(s => `<option ${s === i.estado ? 'selected' : ''}>${s}</option>`).join('')}</select>`
    : '';
  const borrar = esAdmin() ? `<button class="peligro" data-accion="borrar" data-id="${i.id}">Eliminar</button>` : '';
  return `<tr>
    <td>${esc(i.id)}</td>
    <td><strong>${esc(i.titulo)}</strong><br>${esc(i.descripcion)}</td>
    <td><span class="estado ${esc(i.estado)}">${esc(i.estado)}</span></td>
    <td>${esc(i.autorNombre)}<br><small>${esc(i.autorEmail)}</small></td>
    <td>${esc((i.fechaCreacion || '').replace('T', ' ').slice(0, 16))}</td>
    <td class="acciones">${estados}${borrar}</td></tr>`;
}

function pintarIncidencias(lista) {
  $('tabla-incidencias').innerHTML = lista.length
    ? lista.map(filaIncidencia).join('')
    : '<tr><td colspan="6">No hay incidencias</td></tr>';
}

async function cargarIncidencias() {
  try { pintarIncidencias(await Api.incidencias()); } catch (e) { mostrarError(e); }
}

$('form-incidencia').addEventListener('submit', async (ev) => {
  ev.preventDefault();
  const f = Object.fromEntries(new FormData(ev.target));
  try {
    await Api.crearIncidencia(f);
    mostrar('Incidencia creada');
    ev.target.reset();
    cargarIncidencias();
  } catch (e) { mostrarError(e); }
});

// Consultar una incidencia concreta por id (si es ajena y eres USER, la API devuelve 403)
$('form-buscar').addEventListener('submit', async (ev) => {
  ev.preventDefault();
  try {
    const i = await Api.incidencia(new FormData(ev.target).get('id'));
    $('mensaje').hidden = true;
    pintarIncidencias([i]);
  } catch (e) { mostrarError(e); }
});
$('btn-recargar').addEventListener('click', cargarIncidencias);

// Cambiar estado / eliminar (delegación de eventos sobre la tabla)
$('tabla-incidencias').addEventListener('change', async (ev) => {
  if (ev.target.dataset.accion !== 'estado') return;
  try {
    await Api.cambiarEstado(ev.target.dataset.id, ev.target.value);
    mostrar('Estado actualizado');
  } catch (e) { mostrarError(e); cargarIncidencias(); }
});
$('tabla-incidencias').addEventListener('click', async (ev) => {
  if (ev.target.dataset.accion !== 'borrar') return;
  if (!confirm('¿Eliminar la incidencia ' + ev.target.dataset.id + '?')) return;
  try {
    await Api.borrarIncidencia(ev.target.dataset.id);
    mostrar('Incidencia eliminada');
    cargarIncidencias();
  } catch (e) { mostrarError(e); }
});

// ---------- Administración de usuarios ----------
async function cargarUsuarios() {
  try {
    const lista = await Api.usuarios();
    $('tabla-usuarios').innerHTML = lista.map(u => `<tr>
      <td>${esc(u.email)}</td><td>${esc(u.nombre)} ${esc(u.apellidos)}</td><td>${esc(u.roles)}</td>
      <td class="acciones"><select id="rol-${esc(u.id)}">${ROLES.map(r => `<option ${r === u.roles ? 'selected' : ''}>${r}</option>`).join('')}</select>
      <button data-accion="rol" data-id="${esc(u.id)}">Guardar</button></td></tr>`).join('');
  } catch (e) { mostrarError(e); }
}

$('tabla-usuarios').addEventListener('click', async (ev) => {
  if (ev.target.dataset.accion !== 'rol') return;
  const id = ev.target.dataset.id;
  try {
    await Api.cambiarRol(id, $('rol-' + id).value);
    mostrar('Rol actualizado. El usuario verá el cambio al iniciar sesión de nuevo.');
    cargarUsuarios();
  } catch (e) { mostrarError(e); }
});

actualizarVista();
