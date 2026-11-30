import { api } from "./axiosClient";

const ROLES_ID = { ADMIN: 1, VENDEDOR: 2, CLIENTE: 3 };
const ROLES_API = { 1: "ADMIN", 2: "VENDEDOR", 3: "CLIENTE" };

export function mapearUsuario(usuario) {
  if (!usuario) return null;
  const rol = String(usuario.rol || "").toUpperCase();
  return {
    ...usuario,
    id: Number(usuario.id),
    correo: usuario.correo || usuario.email || "",
    rolId: Number(usuario.rolId || ROLES_ID[rol] || 3),
    estado: String(usuario.estado || "ACTIVO").toUpperCase() === "INACTIVO" ? "Inactivo" : "Activo",
    regionId: usuario.regionId == null ? "" : Number(usuario.regionId),
    comunaId: usuario.comunaId == null ? "" : Number(usuario.comunaId),
    fechaNacimiento: usuario.fechaNacimiento || ""
  };
}

function cuerpoUsuario(datos, { incluirPassword = false } = {}) {
  const cuerpo = {
    run: datos.run?.trim().toUpperCase(),
    nombre: datos.nombre?.trim(),
    apellidos: datos.apellidos?.trim(),
    email: String(datos.correo || datos.email || "").trim().toLowerCase(),
    fechaNacimiento: datos.fechaNacimiento || null,
    regionId: Number(datos.regionId),
    comunaId: Number(datos.comunaId),
    direccion: datos.direccion?.trim(),
    rol: ROLES_API[Number(datos.rolId)] || "CLIENTE",
    estado: String(datos.estado || "Activo").toUpperCase() === "INACTIVO" ? "INACTIVO" : "ACTIVO"
  };
  if (incluirPassword) cuerpo.password = datos.password || "";
  return cuerpo;
}

export async function listarUsuarios() {
  const { data } = await api.get("/usuarios");
  return data.map(mapearUsuario).sort((a, b) => a.nombre.localeCompare(b.nombre));
}

export async function obtenerUsuario(run) {
  const usuarios = await listarUsuarios();
  const usuario = usuarios.find((item) => item.run.toUpperCase() === String(run).toUpperCase());
  if (!usuario) throw new Error("Usuario no encontrado.");
  return usuario;
}

export async function crearUsuario(datos) {
  const { data } = await api.post("/usuarios", cuerpoUsuario(datos, { incluirPassword: true }));
  return mapearUsuario(data);
}

export async function actualizarUsuario(run, datos) {
  const actual = await obtenerUsuario(run);
  const { data } = await api.put(`/usuarios/${actual.id}`, cuerpoUsuario(datos, { incluirPassword: true }));
  return mapearUsuario(data);
}

export async function eliminarUsuario(run) {
  const actual = await obtenerUsuario(run);
  await api.delete(`/usuarios/${actual.id}`);
}

export async function actualizarMiPerfil(datos) {
  const { data } = await api.put("/usuarios/perfil", {
    nombre: datos.nombre?.trim(),
    apellidos: datos.apellidos?.trim(),
    direccion: datos.direccion?.trim()
  });
  return mapearUsuario(data);
}
