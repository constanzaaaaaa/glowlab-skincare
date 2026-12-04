// Mensajes de API orientados al usuario; no confundir un fallo del servidor con credenciales incorrectas.
export function mensajeErrorApi(error) {
  const datos = error.response?.data;
  const ruta = error.config?.url?.split("?")[0];
  if (error.response?.status === 401 && ruta === "/auth/login") {
    return "El correo o la contraseña son incorrectos.";
  }
  return datos?.detail ||
    datos?.message ||
    datos?.error_description ||
    (typeof datos === "string" ? datos : null) ||
    (error.code === "ERR_NETWORK"
      ? "No se pudo conectar con el backend. Comprueba que el API Gateway esté iniciado en http://localhost:8080."
      : error.message) ||
    "Ocurrió un error al comunicarse con el servidor.";
}
