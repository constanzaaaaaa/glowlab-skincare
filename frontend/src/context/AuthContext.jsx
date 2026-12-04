import { createContext, useCallback, useEffect, useMemo, useState } from "react";
import { cerrarSesionApi, iniciarSesion, obtenerSesionActual, registrarUsuario } from "../api/authApi";
import { actualizarMiPerfil } from "../api/usuariosApi";
import { EVENTO_AUTH, TOKEN_KEY, USUARIO_KEY } from "../api/axiosClient";

export const AuthContext = createContext(null);
export const ROLES = { ADMINISTRADOR: 1, VENDEDOR: 2, CLIENTE: 3 };

export function AuthProvider({ children }) {
  const [usuario, setUsuario] = useState(null);
  const [cargando, setCargando] = useState(true);

  useEffect(() => {
    let activo = true;
    obtenerSesionActual()
      .then((actual) => { if (activo) setUsuario(actual); })
      .finally(() => { if (activo) setCargando(false); });

    const cambioSesion = (evento) => {
      if (activo) setUsuario(evento.detail?.usuario || null);
    };
    const cambioStorage = (evento) => {
      if (evento.key === TOKEN_KEY || evento.key === USUARIO_KEY) {
        obtenerSesionActual().then((actual) => { if (activo) setUsuario(actual); });
      }
    };
    window.addEventListener(EVENTO_AUTH, cambioSesion);
    window.addEventListener("storage", cambioStorage);
    return () => {
      activo = false;
      window.removeEventListener(EVENTO_AUTH, cambioSesion);
      window.removeEventListener("storage", cambioStorage);
    };
  }, []);

  const login = useCallback(async (correo, password) => {
    const usuarioLogueado = await iniciarSesion(correo, password);
    setUsuario(usuarioLogueado);
    return usuarioLogueado;
  }, []);

  const logout = useCallback(async () => {
    await cerrarSesionApi();
    setUsuario(null);
  }, []);

  const registro = useCallback(async (datos) => registrarUsuario(datos), []);

  const actualizarPerfil = useCallback(async (datos) => {
    const actualizado = await actualizarMiPerfil(datos);
    setUsuario(actualizado);
    return actualizado;
  }, []);

  const valor = useMemo(() => ({
    usuario, cargando, login, logout, registro, actualizarPerfil,
    estaAutenticado: Boolean(usuario),
    esAdmin: usuario?.rolId === ROLES.ADMINISTRADOR,
    esVendedor: usuario?.rolId === ROLES.VENDEDOR,
    esCliente: usuario?.rolId === ROLES.CLIENTE
  }), [usuario, cargando, login, logout, registro, actualizarPerfil]);

  return <AuthContext.Provider value={valor}>{children}</AuthContext.Provider>;
}
