import React from "react";
import { Navigate } from "react-router-dom";
import { useAuth } from "./AuthProvider";
import { autorizado } from "../config/menuConfig";
export default function PermisoProtegido({ regla, permiso, permisos, soloAdmin=false, todos=false, children }) {
 const { usuario, cargando } = useAuth();
 if(cargando) return <p role="status">Verificando sesión…</p>;
 if(!usuario) return <Navigate to="/login" replace/>;
 const lista=permisos || (permiso?[permiso]:[]);
 const ok=regla ? autorizado(usuario,regla) : soloAdmin ? usuario.codigoRol==='ADMIN' : lista.length>0 && (todos?lista.every(p=>usuario.permisos.includes(p)):lista.some(p=>usuario.permisos.includes(p)));
 return ok ? children : <Navigate to="/" replace/>;
}
