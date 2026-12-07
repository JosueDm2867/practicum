import React, { useState } from 'react';
import api from '../../config/api';
import { useAuth } from '../../components/AuthProvider';
import { Panel, btn, primary, field, Tabla, Celda, usePagina, useConsulta, Pie, Estado, mensaje, Campo } from './comun';

const base = '/seguimiento/integral';
const pct = v => v == null ? 'Sin evaluación' : `${Number(v).toFixed(2)}%`;
const usd = v => v == null ? '—' : Number(v).toLocaleString('es-EC', { style: 'currency', currency: 'USD' });
const anioActual = Number(new Intl.DateTimeFormat('en', { timeZone: 'America/Guayaquil', year: 'numeric' }).format(new Date()));

export default function SeguimientoIntegral({ cerrar }) {
  const { tienePermiso: can } = useAuth();
  const [tab, setTab] = useState('resumen');
  const [anio, setAnio] = useState(anioActual - 1);
  const [rev, setRev] = useState(0);
  const [error, setError] = useState('');
  const [busy, setBusy] = useState(false);
  const [meta, setMeta] = useState(null);
  const [buscar, setBuscar] = useState('');
  const [responsable, setResponsable] = useState(null);
  const [plazo, setPlazo] = useState('');
  const [descripcion, setDescripcion] = useState('');
  const [hist, setHist] = useState(null);
  const [cambio, setCambio] = useState(null);
  const [obs, setObs] = useState('');
  const resumen = useConsulta(tab === 'resumen' ? `${base}/resumen` : null, { anio }, rev);
  const resultados = usePagina(tab === 'resumen' ? `${base}/resultados` : null, { anio }, rev);
  const proyectos = usePagina(tab === 'finanzas' && can('PRESUPUESTO_CONSULTAR') ? `${base}/proyectos` : null, { anio }, rev);
  const acciones = usePagina(tab === 'acciones' ? `${base}/acciones` : null, {}, rev);
  const usuarios = usePagina(meta && can('SEGUIMIENTO_CORRECTIVA') ? `${base}/responsables` : null, { buscar }, rev);
  const historial = usePagina(hist ? `${base}/acciones/${hist}/historial` : null, {}, rev);
  async function guardar(url, payload, fin) {
    setBusy(true); setError('');
    try { await api.post(url, payload); fin(); setRev(v => v + 1); }
    catch (e) { setError(mensaje(e)); }
    finally { setBusy(false); }
  }
  function cambiarTab(t) { setTab(t); setMeta(null); setHist(null); setCambio(null); setError(''); }
  return <main className="space-y-4">
    <header className="sp-hero"><small>Seguimiento institucional</small><h1>Seguimiento integral y evaluación</h1><p>Resultados validados, ejecución financiera y acciones correctivas.</p></header>
    <Panel>
      <div className="flex flex-wrap gap-2">
        <button className={btn} onClick={cerrar}>Volver a metas</button>
        <button className={tab === 'resumen' ? primary : btn} onClick={() => cambiarTab('resumen')}>Resultados</button>
        {can('PRESUPUESTO_CONSULTAR') && <button className={tab === 'finanzas' ? primary : btn} onClick={() => cambiarTab('finanzas')}>Físico y financiero</button>}
        <button className={tab === 'acciones' ? primary : btn} onClick={() => cambiarTab('acciones')}>Acciones correctivas</button>
      </div>
      {error && <p role="alert" className="text-red-700">{error}</p>}
      {tab !== 'acciones' && <Campo label="Año de evaluación"><input className={field} type="number" min="1900" max="9999" value={anio} onChange={e => setAnio(e.target.value)} /></Campo>}
      {tab === 'resumen' && <>
        <Estado p={resumen}/>
        <div className="grid sm:grid-cols-3 gap-3">{resumen.data?.map(r => <div key={r.tipo} className="border rounded-lg p-3"><strong>{r.tipo}</strong><p>{r.evaluados} / {r.programados} evaluados</p><p className="text-green-700">Satisfactorios: {r.satisfactorios}</p><p className="text-amber-700">En riesgo: {r.riesgo}</p><p className="text-red-700">Críticos: {r.criticos}</p><p>Sin evaluación: {r.sin_evaluacion}</p></div>)}</div>
        <Estado p={resultados}/><Tabla headers={['Instrumento / indicador','Meta','Validado','Cumplimiento','Acción']}>
          {resultados.data?.content?.map(r => <tr key={`${r.tipo}-${r.indicador}`}><Celda>{r.tipo} · {r.instrumento}<br/>{r.nombre}</Celda><Celda>{r.objetivo} {r.unidad}</Celda><Celda>{r.resultado ?? '—'}</Celda><Celda>{pct(r.cumplimiento)}</Celda><Celda>{can('SEGUIMIENTO_CORRECTIVA') && r.reporte && r.cumplimiento != null && Number(r.cumplimiento) < 100 && <button className={btn} onClick={() => {setMeta(r);setResponsable(null);setPlazo('');setDescripcion('');}}>Crear acción</button>}</Celda></tr>)}
        </Tabla><Pie p={resultados}/>
      </>}
      {tab === 'finanzas' && <>
        <p className="text-sm">Solo presupuestos aprobados. Codificado vigente al consultar, no reconstrucción histórica. El avance físico pondera indicadores del propósito con meta anual positiva y requiere todos validados.</p>
        <Estado p={proyectos}/><Tabla headers={['Proyecto','Indicadores evaluados','Físico','Inicial','Codificado','Devengado','Financiero','Brecha (pp)']}>
          {proyectos.data?.content?.map(r => <tr key={r.id_proyecto}><Celda>{r.codigo} · {r.nombre}</Celda><Celda>{r.evaluados}/{r.programados}</Celda><Celda>{pct(r.fisico)}</Celda><Celda>{usd(r.inicial)}</Celda><Celda>{usd(r.codificado)}</Celda><Celda>{usd(r.devengado)}</Celda><Celda>{pct(r.financiero)}</Celda><Celda>{r.fisico == null || r.financiero == null ? '—' : (Number(r.fisico)-Number(r.financiero)).toFixed(2)}</Celda></tr>)}
        </Tabla><Pie p={proyectos}/>
      </>}
      {tab === 'acciones' && <>
        <Estado p={acciones}/><Tabla headers={['Indicador / acción','Responsable','Plazo','Estado','Operaciones']}>
          {acciones.data?.content?.map(r => <tr key={r.id}><Celda>{r.instrumento} · {r.indicador}<br/>{r.descripcion}</Celda><Celda>{r.responsable_nombre}</Celda><Celda>{r.plazo}{r.vencida && <span className="block text-red-700">Vencida</span>}</Celda><Celda>{r.estado}</Celda><Celda><div className="flex flex-wrap gap-1"><button className={btn} onClick={() => setHist(r.id)}>Historial</button>{can('SEGUIMIENTO_CORRECTIVA') && r.propia && ['PENDIENTE','EN_PROCESO'].includes(r.estado) && <button className={btn} onClick={() => {setCambio({id:r.id,accion:r.estado==='PENDIENTE'?'INICIAR':'PRESENTAR'});setObs('');}}> {r.estado==='PENDIENTE'?'Iniciar':'Presentar'}</button>}{can('SEGUIMIENTO_CORRECTIVA_VERIFICAR') && r.verificable && r.estado==='EN_VERIFICACION' && ['CERRAR','DEVOLVER'].map(accion => <button key={accion} className={btn} onClick={() => {setCambio({id:r.id,accion});setObs('');}}>{accion}</button>)}</div></Celda></tr>)}
        </Tabla><Pie p={acciones}/><p className="text-sm">El backend verifica que solo el responsable pueda iniciar o presentar una acción, y que el verificador sea independiente.</p>
      </>}
    </Panel>
    {meta && <Panel><h2 className="font-semibold">Nueva acción: {meta.nombre}</h2><form className="space-y-3" onSubmit={e => {e.preventDefault();guardar(`${base}/acciones`, {seguimiento:meta.reporte,responsable:responsable?.id,plazo,descripcion}, () => cambiarTab('acciones'));}}>
      <Campo label="Descripción"><textarea className={field} required value={descripcion} onChange={e => setDescripcion(e.target.value)}/></Campo>
      <Campo label="Plazo"><input className={field} type="date" required value={plazo} onChange={e => setPlazo(e.target.value)}/></Campo>
      <Campo label="Buscar responsable"><input className={field} value={buscar} onChange={e => setBuscar(e.target.value)}/></Campo>
      <Estado p={usuarios}/><Tabla headers={['Funcionario','Seleccionar']}>{usuarios.data?.content?.map(u => <tr key={u.id}><Celda>{u.nombre} {u.apellido}</Celda><Celda><button type="button" className={btn} onClick={() => setResponsable(u)}>{responsable?.id===u.id?'Seleccionado':'Elegir'}</button></Celda></tr>)}</Tabla><Pie p={usuarios}/>
      <p>Responsable: {responsable ? `${responsable.nombre} ${responsable.apellido}` : 'Sin seleccionar'}</p>
      <button className={primary} disabled={busy || !responsable}>Guardar acción</button> <button type="button" className={btn} onClick={() => setMeta(null)}>Cancelar</button>
    </form></Panel>}
    {cambio && <Panel><h2 className="font-semibold">{cambio.accion} acción #{cambio.id}</h2><form onSubmit={e => {e.preventDefault();guardar(`${base}/acciones/${cambio.id}`, {accion:cambio.accion,observacion:obs}, () => setCambio(null));}}><Campo label="Observación o resultado"><textarea className={field} required value={obs} onChange={e => setObs(e.target.value)}/></Campo><button className={primary} disabled={busy}>Confirmar</button> <button type="button" className={btn} onClick={() => setCambio(null)}>Cancelar</button></form></Panel>}
    {hist && <Panel><h2 className="font-semibold">Historial #{hist}</h2><Estado p={historial}/><Tabla headers={['Fecha','Usuario','Acción','Observación']}>{historial.data?.content?.map(r => <tr key={r.id}><Celda>{r.fecha}</Celda><Celda>{r.usuario}</Celda><Celda>{r.accion}</Celda><Celda>{r.observacion}</Celda></tr>)}</Tabla><Pie p={historial}/><button className={btn} onClick={() => setHist(null)}>Cerrar historial</button></Panel>}
  </main>;
}
