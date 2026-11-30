import { api } from "./axiosClient";

export async function listarCategorias() {
  const { data } = await api.get("/catalogo/categorias");
  return data.map((categoria) => ({ ...categoria, id: Number(categoria.id) }));
}

export async function crearCategoria(nombre) {
  const { data } = await api.post("/catalogo/categorias", { nombre: String(nombre || "").trim() });
  return { ...data, id: Number(data.id) };
}

export async function listarRegiones() {
  const { data } = await api.get("/usuarios/regiones");
  return data.map((region) => ({ ...region, id: Number(region.id) }));
}

export async function listarComunas(regionId) {
  const url = regionId
    ? `/usuarios/regiones/${Number(regionId)}/comunas`
    : "/usuarios/comunas";
  const { data } = await api.get(url);
  return data.map((comuna) => ({
    ...comuna,
    id: Number(comuna.id),
    regionId: Number(comuna.regionId)
  }));
}

export async function listarRoles() {
  return [
    { id: 1, nombre: "Administrador" },
    { id: 2, nombre: "Vendedor" },
    { id: 3, nombre: "Cliente" }
  ];
}
