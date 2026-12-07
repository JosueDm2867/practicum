import React from "react";
import {useAuth} from "./AuthProvider";
import {menuVisible} from "../config/menuConfig";
import SidebarItem from "./SidebarItem";
import Icono from "./Icono";
export default function Sidebar({onNavigate,onClose}) {
 const {usuario,logout}=useAuth(); const items=menuVisible(usuario);
 const groups=[...new Set(items.map(m=>m.group))];
 return <aside className="sp-sidebar"><div className="sp-stripe"/><div className="sp-brand"><Icono nombre="chart" size={30}/><div><strong>SIPeIP</strong><small>PLATAFORMA INSTITUCIONAL</small></div><button className="sp-mobile-close" onClick={onClose} aria-label="Cerrar menú"><Icono nombre="close"/></button></div><nav aria-label="Navegación principal" className="sp-nav"><SidebarItem to="/" label="Inicio" icon="home" onClick={onNavigate}/>{groups.map(g=><section key={g}><h2>{g}</h2>{items.filter(m=>m.group===g).map(m=><SidebarItem key={m.to} {...m} onClick={onNavigate}/>)}</section>)}</nav><div className="sp-sidebar-footer"><span>{usuario?.rol}</span><button onClick={logout}><Icono nombre="logout"/>Cerrar sesión</button></div></aside>;
}
