import axios from "axios";

export const TOKEN_KEY = "glowlab_access_token_v1";
export const USUARIO_KEY = "glowlab_usuario_v1";
export const EVENTO_AUTH = "glowlab:auth";

const API_URL = import.meta.env?.VITE_API_URL || "http://localhost:8080/api/v1";

export const api = axios.create({
  baseURL: API_URL.replace(/\/+$/, ""),
  timeout: 15000,
  headers: { "Content-Type": "application/json" }
});

export function obtenerToken() {
  return typeof localStorage === "undefined" ? null : localStorage.getItem(TOKEN_KEY);
}

export function guardarToken(token) {
  if (typeof localStorage !== "undefined") {
    if (token) localStorage.setItem(TOKEN_KEY, token);
    else localStorage.removeItem(TOKEN_KEY);
  }
}

export function guardarUsuarioSesion(usuario) {
  if (typeof localStorage === "undefined") return;
  if (usuario) {
    const resumen = {
      id: usuario.id,
      run: usuario.run,
      nombre: usuario.nombre,
      apellidos: usuario.apellidos,
      correo: usuario.correo,
      rolId: usuario.rolId
    };
    localStorage.setItem(USUARIO_KEY, JSON.stringify(resumen));
  } else {
    localStorage.removeItem(USUARIO_KEY);
  }
  if (typeof window !== "undefined") {
    window.dispatchEvent(new CustomEvent(EVENTO_AUTH, { detail: { usuario } }));
  }
}

export function obtenerUsuarioSesion() {
  if (typeof localStorage === "undefined") return null;
  try {
    const usuario = JSON.parse(localStorage.getItem(USUARIO_KEY));
    return usuario && typeof usuario === "object" ? usuario : null;
  } catch {
    return null;
  }
}

export function cerrarSesionLocal() {
  guardarToken(null);
  guardarUsuarioSesion(null);
}

api.interceptors.request.use((config) => {
  const token = obtenerToken();
  if (token) config.headers.Authorization = `Bearer ${token}`;
  return config;
});

api.interceptors.response.use(
  (respuesta) => respuesta,
  (error) => {
    const datos = error.response?.data;
    const mensaje =
      datos?.detail ||
      datos?.message ||
      datos?.error_description ||
      (typeof datos === "string" ? datos : null) ||
      (error.code === "ERR_NETWORK"
        ? "No se pudo conectar con el backend. Comprueba que el API Gateway esté iniciado en http://localhost:8080."
        : error.message) ||
      "Ocurrió un error al comunicarse con el servidor.";
    return Promise.reject(new Error(mensaje));
  }
);

export function rutaImagen(imagen) {
  if (!imagen) return "/static/img/logo.avif";
  if (/^(https?:)?\/\//i.test(imagen) || imagen.startsWith("/")) return imagen;
  return "/static/img/" + imagen.replace(/^static\/img\//, "").replace(/^img\//, "");
}
