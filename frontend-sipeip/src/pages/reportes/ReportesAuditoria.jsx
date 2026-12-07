import React, {useEffect,useState} from "react";
import api from "../../config/api";
import {useAuth} from "../../components/AuthProvider";
import Paginacion from "../../components/ui/Paginacion";
export default function ReportesAuditoria(){
    const {usuario,tienePermiso}=useAuth();
    const [catalogo,setCatalogo]=useState([]),[tipo,setTipo]=useState(""),[page,setPage]=useState(0),[size,setSize]=useState(10);
    const [data,setData]=useState(null),[error,setError]=useState(""),[busy,setBusy]=useState(false),[exportando,setExportando]=useState(false);
    useEffect(()=>{let live=true;setCatalogo([]);setTipo("");setData(null);setError("");if(!usuario)return ()=>{live=false};
        const audit=usuario.permisos.includes("AUDITORIA_CONSULTAR")?[{codigo:"auditoria",titulo:"Auditoría digital"}]:[];
        const prom=usuario.permisos.includes("REPORTE_CONSULTAR")?api.get("/reportes/gestion/catalogo").then(r=>r.data):Promise.resolve([]);
        prom.then(items=>{if(live){const list=[...items,...audit];setCatalogo(list);setTipo(list[0]?.codigo||"");}}).catch(()=>{if(live){setCatalogo(audit);setTipo(audit[0]?.codigo||"");setError("No se pudo cargar el catálogo de reportes.");}});return()=>{live=false};},[usuario]);
    useEffect(()=>{let live=true;setData(null);if(!tipo)return()=>{live=false};setBusy(true);setError("");api.get(`/reportes/gestion/${tipo}`,{params:{page,size}}).then(r=>{if(live)setData(r.data)}).catch(()=>{if(live)setError("No se pudo consultar el reporte. Comprueba permisos y migraciones.");}).finally(()=>{if(live)setBusy(false)});return()=>{live=false};},[tipo,page,size,usuario]);
    async function descargar(formato){setExportando(true);setError("");try{const r=await api.get(`/reportes/gestion/${tipo}/exportar`,{params:{formato},responseType:"blob"});const url=URL.createObjectURL(r.data);const a=document.createElement("a");a.href=url;a.download=`${tipo}.${formato}`;a.click();setTimeout(()=>URL.revokeObjectURL(url),1000);}catch(e){setError("No se pudo exportar. Límite: 5000 registros; comprueba permisos.");}finally{setExportando(false)}}
    const cols=Object.keys(data?.content?.[0]||{});
    const puedeExportar=tipo==="auditoria"?tienePermiso("AUDITORIA_EXPORTAR"):tienePermiso("REPORTE_EXPORTAR")&&tienePermiso("REPORTE_GENERAR");
    return <main className="p-4 space-y-4 min-w-0">
        <header className="bg-blue-950 text-white rounded-xl p-5"><h1 className="text-2xl font-bold">Reportes y auditoría digital</h1><p>Información institucional y trazabilidad</p></header>
        <section className="bg-white rounded-xl border p-4 space-y-4">
            <label className="block font-medium">Seleccione un reporte<select className="block w-full border rounded p-2 mt-1" value={tipo} onChange={e=>{setTipo(e.target.value);setPage(0)}}>{!catalogo.length&&<option value="">Sin reportes autorizados</option>}{catalogo.map(r=><option key={r.codigo} value={r.codigo}>{r.titulo}</option>)}</select></label>
            {puedeExportar&&tipo&&<div className="flex flex-wrap gap-2"><button disabled={exportando||busy||!data} onClick={()=>descargar("pdf")} className="bg-blue-900 text-white rounded px-4 py-2 disabled:opacity-50">PDF</button><button disabled={exportando||busy||!data} onClick={()=>descargar("csv")} className="border rounded px-4 py-2 disabled:opacity-50">CSV para Excel</button></div>}
            {error&&<p role="alert" className="text-red-700">{error}</p>}{busy&&<p role="status">Cargando…</p>}{data&&<><p className="text-sm text-slate-600">{data.totalElements} registros</p>{!cols.length?<p>Sin registros.</p>:<div className="overflow-x-auto"><table className="w-full text-sm text-left"><thead className="bg-slate-100"><tr>{cols.map(c=><th key={c} className="p-2">{c.replaceAll("_"," ")}</th>)}</tr></thead><tbody>{data.content.map((r,i)=><tr key={i} className="border-b">{cols.map(c=><td key={c} className="p-2 max-w-xs break-words">{r[c]==null?"—":String(r[c])}</td>)}</tr>)}</tbody></table></div>}<Paginacion page={page} size={size} totalPages={data.totalPages} totalElements={data.totalElements} onPage={setPage} onSize={n=>{setSize(n);setPage(0)}}/></>}
        </section>
    </main>;
}
