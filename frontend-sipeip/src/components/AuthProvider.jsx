import React, { createContext, useState, useEffect, useContext, useCallback, useRef } from "react";
import axios from "axios";
import api, { instalarInterceptors } from "../config/api";

export const AuthContext = createContext(null);
export const useAuth = () => useContext(AuthContext);

function validarSesion(data) {
  if (!data || typeof data.correo !== "string" || typeof data.rol !== "string" ||
      typeof data.codigoRol !== "string" || !data.codigoRol ||
      !Array.isArray(data.permisos) || !data.permisos.every(p => typeof p === "string")) {
    throw new Error("Respuesta de sesión inválida");
  }
  return { ...data, permisos: [...new Set(data.permisos)] };
}

export default function AuthProvider({ children }) {
  const [usuario, setUsuario] = useState(null);
  const [cargando, setCargando] = useState(true);
  const [errorSesion, setErrorSesion] = useState("");
  const version = useRef(0);

  const logout = useCallback(() => {
    version.current++;
    localStorage.removeItem("token");
    setUsuario(null);
    setCargando(false);
  }, []);

  const cargarSesion = useCallback(async () => {
    const token = localStorage.getItem("token");
    const actual = ++version.current;
    if (!token) { setUsuario(null); setCargando(false); return null; }
    const { data } = await api.get("/auth/me", { headers: { Authorization: `Bearer ${token}` } });
    const perfil = validarSesion(data);
    if (actual !== version.current || token !== localStorage.getItem("token")) return null;
    setUsuario(perfil);
    setErrorSesion("");
    setCargando(false);
    return perfil;
  }, []);

  useEffect(() => {
    const expirada = () => { logout(); setErrorSesion("Tu sesión ha expirado. Inicia sesión nuevamente."); };
    const limpiarApi = instalarInterceptors(api, expirada);
    // Compatibilidad temporal con las páginas existentes que importan axios directamente.
    const limpiarAxios = instalarInterceptors(axios, expirada);
    let vigente = true;
    const restaurar = async () => {
      try { await cargarSesion(); }
      catch (error) {
        if (vigente) { logout(); setErrorSesion("No se pudo verificar la sesión. Vuelve a iniciar sesión."); }
      }
    };
    restaurar();
    const sincronizar = e => {
      if (e.key === "token" || e.key === null) {
        setUsuario(null); setCargando(true); restaurar();
      }
    };
    const actualizar = () => {
      if (localStorage.getItem("token")) restaurar();
    };
    window.addEventListener("storage", sincronizar);
    window.addEventListener("focus", actualizar);
    return () => {
      vigente = false; version.current++;
      limpiarApi(); limpiarAxios();
      window.removeEventListener("storage", sincronizar);
      window.removeEventListener("focus", actualizar);
    };
  }, [cargarSesion, logout]);

  const iniciarSesion = async (correo, password) => {
    logout(); setErrorSesion("");
    const { data } = await api.post("/auth/login", { correo, password });
    if (typeof data?.token !== "string" || !data.token) throw new Error("Token no recibido");
    localStorage.setItem("token", data.token);
    try {
      const perfil = await cargarSesion();
      if (!perfil) throw new Error("Sesión no confirmada");
      return perfil;
    } catch (error) { logout(); throw error; }
  };

  const esAdmin = usuario?.codigoRol === "ADMIN";
  const tienePermiso = permiso => Boolean(usuario && typeof permiso === "string" && usuario.permisos.includes(permiso));
  const tieneAlgunPermiso = permisos => Array.isArray(permisos) && permisos.some(tienePermiso);

  return <AuthContext.Provider value={{ usuario, cargando, errorSesion, iniciarSesion, logout, esAdmin, tienePermiso, tieneAlgunPermiso, actualizarSesion: cargarSesion }}>
    {children}
  </AuthContext.Provider>;
}
