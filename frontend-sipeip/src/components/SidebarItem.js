import React from "react";
import {NavLink} from "react-router-dom";
import Icono from "./Icono";
export default function SidebarItem({to,label,icon,onClick}) {return <NavLink end={to==='/'} to={to} onClick={onClick} className={({isActive})=>`sp-nav-item ${isActive?'sp-active':''}`}><Icono nombre={icon}/><span>{label}</span></NavLink>;}
