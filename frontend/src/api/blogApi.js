import { api } from "./axiosClient";

function mapearArticulo(articulo) {
  return {
    ...articulo,
    id: articulo.slug,
    fecha: articulo.fecha,
    contenido: String(articulo.contenido || "")
      .split(/\r?\n\s*\r?\n/)
      .map((parrafo) => parrafo.trim())
      .filter(Boolean)
  };
}

export async function listarNoticias() {
  const { data } = await api.get("/contenido/articulos");
  return data.map(mapearArticulo).sort((a, b) => String(b.fecha).localeCompare(String(a.fecha)));
}

export async function obtenerNoticia(slug) {
  const { data } = await api.get(`/contenido/articulos/${encodeURIComponent(slug)}`);
  return mapearArticulo(data);
}
