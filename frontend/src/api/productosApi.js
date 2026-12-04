import { api } from "./axiosClient";

function estadoFrontend(estado) {
  return String(estado || "ACTIVO").toUpperCase() === "INACTIVO" ? "Inactivo" : "Activo";
}

export function mapearProducto(producto) {
  return {
    ...producto,
    id: Number(producto.id),
    precio: Number(producto.precio),
    stock: Number(producto.stock),
    stockCritico: Number(producto.stockCritico || 0),
    categoriaId: Number(producto.categoriaId),
    estado: estadoFrontend(producto.estado),
    ofertaTipo: producto.ofertaTipo || "ninguna",
    descuentoPorcentaje: Number(producto.descuentoPorcentaje || 0)
  };
}

function cuerpoProducto(datos) {
  return {
    codigo: datos.codigo?.trim(),
    nombre: datos.nombre?.trim(),
    descripcion: datos.descripcion?.trim() || "",
    precio: Number(datos.precio),
    stock: Number(datos.stock),
    stockCritico: Number(datos.stockCritico || 0),
    categoriaId: Number(datos.categoriaId),
    imagen: datos.imagen?.trim() || "",
    estado: String(datos.estado || "Activo").toUpperCase() === "INACTIVO" ? "INACTIVO" : "ACTIVO",
    ofertaTipo: datos.ofertaTipo || "ninguna",
    descuentoPorcentaje: Number(datos.descuentoPorcentaje || 0)
  };
}

export async function listarProductos({ search = "", categoriaId = "", soloActivos = true } = {}) {
  const { data } = await api.get("/catalogo/productos", { params: { soloActivos } });
  const texto = String(search).trim().toLowerCase();
  return data
    .map(mapearProducto)
    .filter((producto) =>
      (!texto || producto.nombre.toLowerCase().includes(texto)) &&
      (!categoriaId || producto.categoriaId === Number(categoriaId))
    )
    .sort((a, b) => a.codigo.localeCompare(b.codigo));
}

export async function obtenerProducto(codigo) {
  const { data } = await api.get(`/catalogo/productos/codigo/${encodeURIComponent(codigo)}`);
  return mapearProducto(data);
}

export async function crearProducto(datos) {
  const { data } = await api.post("/catalogo/productos", cuerpoProducto(datos));
  return mapearProducto(data);
}

export async function actualizarProducto(codigo, datos) {
  const actual = await obtenerProducto(codigo);
  const { data } = await api.put(`/catalogo/productos/${actual.id}`, cuerpoProducto(datos));
  return mapearProducto(data);
}

export async function eliminarProducto(codigo) {
  const actual = await obtenerProducto(codigo);
  await api.delete(`/catalogo/productos/${actual.id}`);
}
