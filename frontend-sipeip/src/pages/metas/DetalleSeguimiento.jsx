import React, { useState } from 'react';
import { useAuth } from '../../components/AuthProvider';
import api from '../../config/api';
import { Panel, Campo, field, btn, primary, Tabla, Celda, useConsulta, usePagina, Pie, Estado, mensaje } from './comun';

export default function DetalleSeguimiento({meta, cerrar}) {
  const { tienePermiso: can } = useAuth();
  const [id, setId] = useState(meta.reporte || null);
  const [rev, setRev] = useState(0);
  const [error, setError] = useState('');
  const [busy, setBusy] = useState(false);
  const [obs, setObs] = useState('');
  const [archivo, setArchivo] = useState(null);
  const url = id ? `/seguimiento/${id}` : null;
  const c = useConsulta(url, {}, rev);
  const ev = usePagina(url ? `${url}/registros/evidencias` : null, {}, rev);
  const hi = usePagina(url ? `${url}/registros/historial` : null, {}, rev);
  const r = c.data;
  const editable = !id || ['BORRADOR','OBSERVADO'].includes(r?.estado);
  async function ejecutar(fn) {
    setBusy(true); setError('');
    try { await fn(); setRev(x=>x+1); } catch(e) { setError(mensaje(e)); } finally { setBusy(false); }
  }
  async function guardar(datos) {
    await ejecutar(async()=>{
      const body = {...datos,tipo:meta.tipo,indicador:meta.indicador,anio:meta.anio};
      const res = id ? await api.put(url,body) : await api.post('/seguimiento',body);
      setId(res.data.id);
    });
  }
  async function descargar(doc) {
    await ejecutar(async()=>{
      const res = await api.get(`${url}/evidencias/${doc.id}`,{responseType:'blob'});
      const href=URL.createObjectURL(res.data); const a=document.createElement('a');a.href=href;a.download=doc.nombre;a.click();setTimeout(()=>URL.revokeObjectURL(href),1000);
    });
  }
  const acciones = [];
  if(editable && can('SEGUIMIENTO_ENVIAR')) acciones.push('ENVIAR');
  if(r?.estado==='EN_REVISION' && can('SEGUIMIENTO_REVISAR')) acciones.push('REVISAR');
  if(r?.estado==='REVISADO' && can('SEGUIMIENTO_VALIDAR')) acciones.push('VALIDAR');
  if(can('SEGUIMIENTO_OBSERVAR') && ((r?.estado==='EN_REVISION' && can('SEGUIMIENTO_REVISAR')) || (r?.estado==='REVISADO' && can('SEGUIMIENTO_VALIDAR')))) acciones.push('OBSERVAR');
  return <main className="space-y-4">
    <button className={btn} onClick={cerrar}>Volver a metas</button>
    <header className="sp-hero"><small>{meta.tipo} · {meta.anio}</small><h1>{meta.nombre}</h1><p>{meta.instrumento}</p></header>
    {error && <p role="alert" className="text-red-700">{error}</p>}
    {id && <Estado p={c}/>}
    <Panel>
      <div className="grid sm:grid-cols-3 gap-3"><div>Meta: <strong>{r?.objetivo ?? meta.objetivo}</strong></div><div>Unidad: {r?.unidad ?? meta.unidad}</div><div>Estado: <strong>{r?.estado || 'PENDIENTE'}</strong></div></div>
      {r && <p>Cumplimiento {r.estado==='VALIDADO'?'validado':'preliminar'}: {r.cumplimiento==null?'No evaluable':`${Number(r.cumplimiento).toFixed(2)}%`} · {r.semaforo}</p>}
      {(!id || r) && <Editor key={`${id}-${rev}`} meta={meta} datos={r} editable={editable && can(id?'SEGUIMIENTO_EDITAR':'SEGUIMIENTO_REGISTRAR_AVANCE')} busy={busy} guardar={guardar}/>}
    </Panel>
    {id && r && <>
      <Panel><h2 className="font-bold">Evidencias PDF</h2>
        {editable && can('SEGUIMIENTO_EVIDENCIA') && <form className="flex flex-wrap gap-2" onSubmit={e=>{e.preventDefault();const form=e.currentTarget;ejecutar(async()=>{const f=new FormData();f.append('archivo',archivo);await api.post(`${url}/evidencias`,f);setArchivo(null);form.reset();});}}><input type="file" accept="application/pdf" required onChange={e=>setArchivo(e.target.files[0])}/><button className={primary} disabled={busy||!archivo}>Adjuntar</button></form>}
        <Estado p={ev}/><Tabla headers={['Documento','Fecha','Acción']}>{ev.data?.content?.map(x=><tr key={x.id}><Celda>{x.nombre}</Celda><Celda>{String(x.fecha).slice(0,10)}</Celda><Celda><button className={btn} disabled={busy} onClick={()=>descargar(x)}>Descargar</button></Celda></tr>)}</Tabla><Pie p={ev}/>
      </Panel>
      {!!acciones.length && <Panel><h2 className="font-bold">Revisión del reporte anual</h2><p className="text-sm">El envío requiere un año cerrado, evidencia y justificación si corresponde.</p><textarea className={field} placeholder="Observación" value={obs} onChange={e=>setObs(e.target.value)}/><div className="flex flex-wrap gap-2">{acciones.map(x=><button key={x} className={primary} disabled={busy} onClick={()=>ejecutar(async()=>{await api.post(`${url}/accion`,{accion:x,observacion:obs});setObs('');})}>{x}</button>)}</div></Panel>}
      <Panel><h2 className="font-bold">Historial</h2><Estado p={hi}/><Tabla headers={['Acción','Usuario','Observación','Fecha']}>{hi.data?.content?.map(x=><tr key={x.id}><Celda>{x.accion}</Celda><Celda>{x.usuario}</Celda><Celda>{x.observacion}</Celda><Celda>{String(x.fecha).slice(0,10)}</Celda></tr>)}</Tabla><Pie p={hi}/></Panel>
    </>}
  </main>;
}
function Editor({meta, datos, editable, busy, guardar}) {
  const [resultado,setResultado]=useState(datos?.resultado ?? '');
  const [metodo,setMetodo]=useState(datos?.metodo || 'ASCENDENTE_DIRECTO');
  const [justificacion,setJustificacion]=useState(datos?.justificacion || '');
  return <form className="space-y-3" onSubmit={e=>{e.preventDefault();guardar({resultado,metodo,justificacion});}}>
    <Campo label="Resultado alcanzado"><input className={field} type="number" min="0" step="0.0001" required disabled={!editable} value={resultado} onChange={e=>setResultado(e.target.value)}/></Campo>
    <Campo label="Método de cálculo"><select className={field} value={metodo} disabled={!editable} onChange={e=>setMetodo(e.target.value)}><option value="ASCENDENTE_DIRECTO">Resultado / meta</option>{meta.tipo!=='PROYECTO' && <><option value="ASCENDENTE_BASE">Avance ascendente desde línea base</option><option value="DESCENDENTE_BASE">Avance descendente desde línea base</option></>}</select></Campo>
    <Campo label="Justificación"><textarea className={field} maxLength={4000} disabled={!editable} value={justificacion} onChange={e=>setJustificacion(e.target.value)}/></Campo>
    {editable && <button className={primary} disabled={busy}>Guardar borrador</button>}
  </form>;
}
