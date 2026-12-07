import React,{useEffect,useState,useRef} from "react";
import api from "../../config/api";
import Paginacion from "../../components/ui/Paginacion";
export const mensaje=e=>e.response?.data?.mensaje||e.response?.data?.message||"No se pudo completar la operación. Comprueba la conexión y los permisos.";
export const tipos={F:"Fortalezas",D:"Debilidades",O:"Oportunidades",A:"Amenazas"};
export const dec=n=>Number(n||0).toFixed(2);
export const btn="px-3 py-2 rounded-md border border-slate-300 bg-white text-slate-800 hover:bg-slate-100 disabled:opacity-50";
export const primary="px-3 py-2 rounded-md bg-blue-900 text-white hover:bg-blue-800 disabled:opacity-50";
export function Campo({label,children}){return <label className="block space-y-1"><span className="block text-sm font-medium text-slate-700">{label}</span>{children}</label>}
export const field="w-full border border-slate-300 rounded-md p-2 bg-white text-slate-800";
export function Panel({children}){return <section className="bg-white border border-slate-200 rounded-xl p-4 space-y-4">{children}</section>}
export function useConsulta(url,params={},rev=0){const [data,D]=useState(null),[error,E]=useState(""),[loading,L]=useState(true);const key=JSON.stringify(params);const previous=useRef(null);useEffect(()=>{let live=true;if(previous.current!==url){D(null);previous.current=url;}E("");L(true);if(!url){D(null);L(false);return;}api.get(url,{params:JSON.parse(key)}).then(r=>{if(live)D(r.data)}).catch(e=>{if(live){D(null);E(mensaje(e))}}).finally(()=>{if(live)L(false)});return()=>{live=false}},[url,key,rev]);return {data,error,loading};}
export function usePagina(url,params={},rev=0){const [page,P]=useState(0),[size,Z]=useState(10);const key=JSON.stringify(params);useEffect(()=>{P(0)},[url,key]);const c=useConsulta(url,{...params,page,size},rev);useEffect(()=>{if(c.data&&page>=c.data.totalPages&&page>0)P(Math.max(0,c.data.totalPages-1))},[c.data,page]);return {...c,page,size,P,Z};}
export function Pie({p}){return p.data?<Paginacion page={p.page} size={p.size} totalPages={p.data.totalPages} totalElements={p.data.totalElements} onPage={p.P} onSize={n=>{p.Z(n);p.P(0)}}/>:null;}
export function Estado({p}){return p.error?<p role="alert" className="text-red-700">{p.error}</p>:p.loading?<p role="status">Cargando…</p>:p.data?.content?.length===0?<p className="text-slate-500">No existen registros.</p>:null;}
export function Buscador({value,onChange}){return <input aria-label="Buscar por código o nombre" className={field} placeholder="Buscar por código o nombre…" value={value} onChange={e=>onChange(e.target.value)}/>;}
export function Tabla({headers,children}){return <div className="overflow-x-auto"><table className="w-full text-sm text-left"><thead className="bg-slate-100"><tr>{headers.map(h=><th key={h} className="p-2">{h}</th>)}</tr></thead><tbody>{children}</tbody></table></div>}
export function Celda({children}){return <td className="p-2 align-top border-b border-slate-100">{children}</td>}
