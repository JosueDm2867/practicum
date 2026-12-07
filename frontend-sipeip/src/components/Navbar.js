import React, { useState } from "react";
import { useAuth } from "./AuthProvider";
import { useLocation } from "react-router-dom";
import { menuVisible } from "../config/menuConfig";
import Icono from "./Icono";

export default function Navbar({ toggleSidebar, isSidebarOpen }) {
    const { usuario, logout, actualizarSesion } = useAuth();
    const { pathname } = useLocation();
    const [busy, setBusy] = useState(false);
    const [error, setError] = useState("");

    const actual = menuVisible(usuario).find(
        m => pathname === m.to || pathname.startsWith(m.to + "/")
    );

    const nombreCompleto = [usuario?.nombre, usuario?.apellido]
        .map(valor => (valor || "").trim())
        .filter(Boolean)
        .join(" ");

    const nombreVisible = nombreCompleto || usuario?.correo+console.log(usuario) || "Usuario"
    const iniciales = nombreCompleto
        ? nombreCompleto.split(/\s+/).slice(0, 2).map(p => p[0]).join("").toUpperCase()
        : (usuario?.correo?.[0] || "U").toUpperCase();

    async function refresh() {
        setBusy(true);
        setError("");
        try {
            await actualizarSesion();
        } catch {
            setError("No se pudo actualizar la sesión.");
        } finally {
            setBusy(false);
        }
    }

    return (
        <header className="sp-header">
            <div className="sp-header-main">
                <button type="button" className="sp-icon-btn"
                    aria-label="Alternar menú" aria-expanded={!!isSidebarOpen}
                    onClick={toggleSidebar}>
                    <Icono nombre="menu" />
                </button>
                <span className="sp-crumb">
                    Inicio{actual ? " / " + actual.label : ""}
                </span>
            </div>
            <div className="sp-profile" style={{ maxWidth: "100%" }}>
                <button type="button" className="sp-icon-btn" disabled={busy}
                    title="Actualizar sesión" aria-label="Actualizar sesión" onClick={refresh}>
                    <Icono nombre="refresh" />
                </button>
                <span className="sp-avatar" style={{ flexShrink: 0 }} aria-hidden="true">
                    {iniciales}
                </span>
                <div className="sp-profile-text" style={{ display: "grid", minWidth: 0, overflowWrap: "anywhere" }}>
                    <strong title={usuario?.correo}>{nombreVisible}</strong>
                    <small>{usuario?.rol}</small>
                </div>
                <button type="button" className="sp-icon-btn" title="Cerrar sesión"
                    aria-label="Cerrar sesión" onClick={logout}>
                    <Icono nombre="logout" />
                </button>
            </div>
            {error && <span role="alert" className="sp-header-error">{error}</span>}
        </header>
    );
}
