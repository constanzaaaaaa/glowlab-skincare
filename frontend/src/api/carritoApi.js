import { api } from "./axiosClient";
import { obtenerProducto } from "./productosApi";

const CLAVE_CARRITO = "glowlab_react_carrito_v1";
export const EVENTO_CARRITO = "glowlab:carrito";

function leerCarrito() {
  try {
    const items = JSON.parse(localStorage.getItem(CLAVE_CARRITO) || "[]");
    return Array.isArray(items) ? items : [];
  } catch {
    return [];
  }
}

function guardarCarrito(items) {
  localStorage.setItem(CLAVE_CARRITO, JSON.stringify(items));
  window.dispatchEvent(new CustomEvent(EVENTO_CARRITO));
}

export async function obtenerCarrito() {
  const carrito = leerCarrito();
  const productos = await Promise.all(carrito.map(async (item) => {
    try {
      const producto = await obtenerProducto(item.codigo);
      if (producto.estado !== "Activo") return null;
      return { codigo: item.codigo, cantidad: Number(item.cantidad), producto };
    } catch {
      return null;
    }
  }));
  return productos.filter(Boolean);
}

export async function agregarItemCarrito(codigo, cantidad = 1) {
  const producto = await obtenerProducto(codigo);
  if (producto.estado !== "Activo") throw new Error("Producto no disponible.");
  if (!Number.isInteger(Number(cantidad)) || Number(cantidad) < 1) {
    throw new Error("La cantidad debe ser un entero positivo.");
  }
  const carrito = leerCarrito();
  const actual = carrito.find((item) => item.codigo === codigo);
  const siguiente = Number(actual?.cantidad || 0) + Number(cantidad);
  if (siguiente > producto.stock) throw new Error(`Solo hay ${producto.stock} unidades disponibles.`);
  if (actual) actual.cantidad = siguiente;
  else carrito.push({ codigo, cantidad: siguiente });
  guardarCarrito(carrito);
  return { codigo, cantidad: siguiente, producto };
}

export async function actualizarItemCarrito(codigo, cantidad) {
  if (!Number.isInteger(Number(cantidad)) || Number(cantidad) < 0) {
    throw new Error("La cantidad debe ser un entero no negativo.");
  }
  const carrito = leerCarrito();
  const item = carrito.find((actual) => actual.codigo === codigo);
  if (!item) throw new Error("No existe ese producto en el carrito.");
  if (Number(cantidad) === 0) {
    guardarCarrito(carrito.filter((actual) => actual.codigo !== codigo));
    return { eliminado: true };
  }
  const producto = await obtenerProducto(codigo);
  if (Number(cantidad) > producto.stock) throw new Error(`Solo hay ${producto.stock} unidades disponibles.`);
  item.cantidad = Number(cantidad);
  guardarCarrito(carrito);
  return { codigo, cantidad: item.cantidad, producto };
}

export async function eliminarItemCarrito(codigo) {
  guardarCarrito(leerCarrito().filter((item) => item.codigo !== codigo));
}

export async function vaciarCarritoApi() {
  guardarCarrito([]);
}

export async function finalizarCompraApi(datosEntrega) {
  const carrito = leerCarrito();
  if (carrito.length === 0) throw new Error("El carrito está vacío.");

  const items = await Promise.all(carrito.map(async ({ codigo, cantidad }) => {
    const producto = await obtenerProducto(codigo);
    if (producto.estado !== "Activo") throw new Error(`Producto no disponible: ${producto.nombre}`);
    if (!Number.isInteger(Number(cantidad)) || Number(cantidad) < 1 || Number(cantidad) > producto.stock) {
      throw new Error(`Stock insuficiente para ${producto.nombre}.`);
    }
    return { productoId: producto.id, cantidad: Number(cantidad) };
  }));

  const { data } = await api.post("/pedidos", {
    items,
    simularRechazo: false,
    entrega: {
      nombre: datosEntrega.nombre?.trim(),
      apellidos: datosEntrega.apellidos?.trim(),
      correo: datosEntrega.correo?.trim().toLowerCase(),
      telefono: datosEntrega.telefono?.trim(),
      direccion: datosEntrega.direccion?.trim(),
      departamento: datosEntrega.departamento?.trim() || "",
      referencia: datosEntrega.referencia?.trim() || "",
      regionId: Number(datosEntrega.regionId),
      region: datosEntrega.region || "",
      comunaId: Number(datosEntrega.comunaId),
      comuna: datosEntrega.comuna || ""
    }
  });

  if (String(data.estado).toUpperCase() !== "PAGADO") {
    throw new Error(data.motivoRechazo || "El backend no confirmó el pedido. Revisa el stock e inténtalo nuevamente.");
  }

  guardarCarrito([]);
  window.dispatchEvent(new CustomEvent("glowlab:pedido"));
  return {
    ...data,
    id: `PED-${String(data.id).padStart(5, "0")}`,
    fecha: data.fechaCreacion,
    ok: true
  };
}
