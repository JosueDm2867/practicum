import React from "react";
import { Navigate } from "react-router-dom";
import { useAuth } from "./AuthProvider";

export default function RolProtegido({ rolRequerido, children }) {
  const { usuario, cargando, esAdmin } = useAuth();
  if (cargando) return <div role="status" className="p-6 text-slate-600">Verificando sesión...</div>;
  if (!usuario) return <Navigate to="/login" replace />;
  const roles = Array.isArray(rolRequerido) ? rolRequerido : [rolRequerido];
  // Compatibilidad temporal con las rutas antiguas de App.js.
  const autorizado = roles.some(rol => typeof rol === "string" && (
    ["ADMIN", "ADMINISTRADOR"].includes(rol.trim().toUpperCase()) ? esAdmin :
    rol.trim().toUpperCase() === usuario.codigoRol || rol.trim().toLowerCase() === usuario.rol.trim().toLowerCase()
  ));
  return autorizado ? children : <Navigate to="/" replace />;
}
