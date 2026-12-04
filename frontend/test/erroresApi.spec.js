import { mensajeErrorApi } from "../src/api/erroresApi";

describe("GlowLab: mensajes de autenticación", () => {
  it("muestra un mensaje claro cuando el login recibe 401 sin cuerpo", () => {
    expect(mensajeErrorApi({
      config: { url: "/auth/login" },
      response: { status: 401, data: "" },
      message: "Request failed with status code 401"
    })).toBe("El correo o la contraseña son incorrectos.");
  });
  it("mantiene un mensaje genérico de credenciales aun si el servidor devuelve detalles", () => {
    expect(mensajeErrorApi({
      config: { url: "/auth/login" },
      response: { status: 401, data: { message: "Unauthorized" } }
    })).toBe("El correo o la contraseña son incorrectos.");
  });
  it("no confunde otros 401 ni errores 500 con una contraseña incorrecta", () => {
    expect(mensajeErrorApi({ config: { url: "/usuarios/perfil" }, response: { status: 401 }, message: "Sesión no autorizada" })).toBe("Sesión no autorizada");
    expect(mensajeErrorApi({ config: { url: "/auth/login" }, response: { status: 500 }, message: "Error del servidor" })).toBe("Error del servidor");
  });
});
