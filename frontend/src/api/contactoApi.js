import { api } from "./axiosClient";

export async function enviarMensajeContacto(datos) {
  const { data } = await api.post("/contenido/mensajes", {
    nombre: datos.nombre?.trim(),
    correo: datos.correo?.trim().toLowerCase(),
    comentario: datos.mensaje?.trim()
  });
  return { ...data, ok: true };
}
