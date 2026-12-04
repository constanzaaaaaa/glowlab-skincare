import { api, cerrarSesionLocal, guardarToken, guardarUsuarioSesion, obtenerToken } from "./axiosClient";
import { mapearUsuario } from "./usuariosApi";

async function obtenerPerfil(usuarioBase) {
  try {
    const { data } = await api.get("/usuarios/perfil");
    return mapearUsuario(data);
  } catch {
    return mapearUsuario(usuarioBase);
  }
}

export async function iniciarSesion(correo, password) {
  const { data } = await api.post("/auth/login", {
    email: String(correo || "").trim().toLowerCase(),
    password
  });
  guardarToken(data.token);
  const usuario = await obtenerPerfil(data.usuario);
  guardarUsuarioSesion(usuario);
  return usuario;
}

export async function obtenerSesionActual() {
  const token = obtenerToken();
  if (!token) return null;
  try {
    const { data } = await api.post("/auth/refresh", { token });
    guardarToken(data.token);
    const usuario = await obtenerPerfil(data.usuario);
    guardarUsuarioSesion(usuario);
    return usuario;
  } catch {
    cerrarSesionLocal();
    return null;
  }
}

export async function cerrarSesionApi() {
  cerrarSesionLocal();
}

export async function registrarUsuario(datos) {
  const { data } = await api.post("/usuarios", {
    run: datos.run?.trim().toUpperCase(),
    nombre: datos.nombre?.trim(),
    apellidos: datos.apellidos?.trim(),
    email: datos.correo?.trim().toLowerCase(),
    password: datos.password,
    fechaNacimiento: datos.fechaNacimiento || null,
    regionId: Number(datos.regionId),
    comunaId: Number(datos.comunaId),
    direccion: datos.direccion?.trim(),
    rol: "CLIENTE",
    estado: "ACTIVO"
  });
  return mapearUsuario(data);
}
