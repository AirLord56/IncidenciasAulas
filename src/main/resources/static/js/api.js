// Capa de acceso a la API: guarda el JWT y lo envía en las rutas protegidas.

const TOKEN_KEY = 'jwt';

const getToken = () => localStorage.getItem(TOKEN_KEY);
const setToken = (t) => localStorage.setItem(TOKEN_KEY, t);
const clearToken = () => localStorage.removeItem(TOKEN_KEY);

// Lee el contenido (payload) del JWT SOLO para adaptar la interfaz.
// La seguridad real la hace el backend: esto no sustituye ninguna comprobación.
function leerToken() {
  const t = getToken();
  if (!t) return null;
  try {
    const b64 = t.split('.')[1].replace(/-/g, '+').replace(/_/g, '/');
    const bytes = Uint8Array.from(atob(b64), c => c.charCodeAt(0));
    return JSON.parse(new TextDecoder().decode(bytes));
  } catch (e) {
    return null;
  }
}

// Error con el código HTTP y el mensaje de la API
class ApiError extends Error {
  constructor(status, message) { super(message); this.status = status; }
}

// Petición genérica. auth=false para /auth/** (rutas públicas).
async function api(path, { method = 'GET', body, auth = true } = {}) {
  const headers = {};
  if (body !== undefined) headers['Content-Type'] = 'application/json';
  if (auth && getToken()) headers['Authorization'] = 'Bearer ' + getToken();

  let resp;
  try {
    resp = await fetch(API_URL + path, { method, headers, body: body !== undefined ? JSON.stringify(body) : undefined });
  } catch (e) {
    throw new ApiError(0, 'No se pudo conectar con el servidor');
  }

  const texto = await resp.text();
  let datos = null;
  try { datos = texto ? JSON.parse(texto) : null; } catch (e) { datos = null; }

  if (!resp.ok) {
    let mensaje = 'Error ' + resp.status;
    if (datos && datos.error) mensaje = datos.error;
    else if (datos && typeof datos === 'object') mensaje = Object.values(datos).join(' · '); // errores de validación
    if (resp.status === 401 && auth) mensaje = 'No autenticado: token ausente, inválido o caducado';
    if (resp.status === 403) mensaje = datos && datos.error ? datos.error : 'Sin permiso para esta operación (403)';
    throw new ApiError(resp.status, mensaje);
  }
  return datos;
}

const Api = {
  login: (email, password) => api('/auth/login', { method: 'POST', body: { email, password }, auth: false }),
  registro: (datos) => api('/auth/register', { method: 'POST', body: datos, auth: false }),
  incidencias: () => api('/incidencias'),
  incidencia: (id) => api('/incidencias/' + id),
  crearIncidencia: (datos) => api('/incidencias', { method: 'POST', body: datos }),
  cambiarEstado: (id, estado) => api('/incidencias/' + id + '/estado', { method: 'PATCH', body: { estado } }),
  borrarIncidencia: (id) => api('/incidencias/' + id, { method: 'DELETE' }),
  usuarios: () => api('/usuarios'),
  cambiarRol: (id, rol) => api('/usuarios/' + id + '/roles', { method: 'PATCH', body: { rol } })
};
