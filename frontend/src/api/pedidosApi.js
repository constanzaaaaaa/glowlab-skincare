import { api, obtenerUsuarioSesion } from "./axiosClient";

function mapearPedido(pedido) {
  const idNumerico = Number(pedido.id);
  const items = (pedido.items || []).map((item) => {
    const cantidad = Number(item.cantidad || 0);
    const precioUnitario = Number(item.precioUnitario || 0);
    const subtotal = Number(item.subtotal ?? precioUnitario * cantidad);
    return {
      ...item,
      codigo: item.codigo || String(item.productoId),
      cantidad,
      precioUnitario,
      subtotal,
      descuento: Number(item.descuento || 0),
      oferta: item.oferta || ""
    };
  });
  const entrega = pedido.entregaNombre ? {
    nombre: pedido.entregaNombre,
    apellidos: pedido.entregaApellidos,
    correo: pedido.entregaCorreo,
    telefono: pedido.entregaTelefono,
    direccion: pedido.entregaDireccion,
    departamento: pedido.entregaDepartamento || "",
    referencia: pedido.entregaReferencia || "",
    regionId: pedido.entregaRegionId,
    region: pedido.entregaRegion || "",
    comunaId: pedido.entregaComunaId,
    comuna: pedido.entregaComuna || ""
  } : null;

  return {
    ...pedido,
    id: `PED-${String(idNumerico).padStart(5, "0")}`,
    fecha: pedido.fechaCreacion || pedido.fecha,
    clienteNombre: pedido.clienteNombre || `Usuario #${pedido.usuarioId}`,
    unidades: items.reduce((suma, item) => suma + item.cantidad, 0),
    items,
    total: Number(pedido.total || 0),
    entrega
  };
}

export async function listarMisPedidos() {
  const usuario = obtenerUsuarioSesion();
  if (!usuario?.id) throw new Error("Inicia sesión para consultar tus compras.");
  const { data } = await api.get(`/pedidos/usuario/${usuario.id}`);
  return data.map(mapearPedido);
}

export async function listarPedidosAdmin() {
  const { data } = await api.get("/pedidos");
  return data.map(mapearPedido);
}

export async function obtenerInformeVentas({ desde } = {}) {
  const todos = await listarPedidosAdmin();
  const pagados = todos.filter((pedido) => String(pedido.estado).toUpperCase() === "PAGADO");
  const pedidos = desde
    ? pagados.filter((pedido) => new Date(pedido.fecha).getTime() >= new Date(desde + "T00:00:00").getTime())
    : pagados;
  const productos = new Map();
  const dias = new Map();
  let totalVentas = 0;
  let unidadesVendidas = 0;

  for (const pedido of pedidos) {
    totalVentas += pedido.total;
    const dia = String(pedido.fecha).slice(0, 10);
    dias.set(dia, (dias.get(dia) || 0) + pedido.total);
    for (const item of pedido.items) {
      unidadesVendidas += item.cantidad;
      const actual = productos.get(item.codigo) || {
        codigo: item.codigo, nombre: item.nombre, unidades: 0, total: 0
      };
      actual.unidades += item.cantidad;
      actual.total += item.subtotal;
      productos.set(item.codigo, actual);
    }
  }

  return {
    pedidos,
    cantidadPedidos: pedidos.length,
    totalVentas,
    unidadesVendidas,
    ticketPromedio: pedidos.length ? Math.round(totalVentas / pedidos.length) : 0,
    productosMasVendidos: [...productos.values()].sort((a, b) => b.unidades - a.unidades),
    ventasPorDia: [...dias.entries()]
      .map(([fecha, total]) => ({ fecha, total }))
      .sort((a, b) => a.fecha.localeCompare(b.fecha))
  };
}
