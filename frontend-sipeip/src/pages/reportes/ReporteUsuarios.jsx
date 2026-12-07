import React, { useState } from "react";
import api from "../../config/api";
export default function ReporteUsuarios(){
    const [error,setError]=useState("");
    const [busy,setBusy]=useState(false);
    async function descargar(){
        setBusy(true);setError("");
        try{const r=await api.get("/reportes/usuarios/pdf",{responseType:"blob"});const url=URL.createObjectURL(r.data);const a=document.createElement("a");a.href=url;a.download="usuarios.pdf";a.click();setTimeout(()=>URL.revokeObjectURL(url),1000);}
        catch(e){setError("No se pudo descargar. Comprueba tus permisos.");}finally{setBusy(false);}
    }
    return <section className="p-4 space-y-4"><h1 className="text-xl font-bold">Reporte de usuarios</h1>{error&&<p role="alert">{error}</p>}<button disabled={busy} onClick={descargar} className="bg-blue-900 text-white rounded px-4 py-2">{busy?"Generando…":"Descargar PDF"}</button></section>;
}
