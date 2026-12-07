import React, { useState } from 'react';
import { useAuth } from '../../components/AuthProvider';
import { Panel, btn, field, Tabla, Celda, usePagina, useConsulta, Pie, Estado } from './comun';
import SeguimientoIntegral from './SeguimientoIntegral';
import DetalleSeguimiento from './DetalleSeguimiento';

export default function ListaMetas() {
  const { tienePermiso: can } = useAuth();
  const [integral, setIntegral] = useState(false);
  const [tipo, setTipo] = useState('');
  const [buscar, setBuscar] = useState('');
  const [seleccion, setSeleccion] = useState(null);
  const [revision, setRevision] = useState(0);
  const [historico, setHistorico] = useState(!can('SEGUIMIENTO_CONSULTAR'));
  const [pagina, setPagina] = useState(0);
  const p = usePagina(!historico && can('SEGUIMIENTO_CONSULTAR') ? '/seguimiento' : null, { tipo, buscar }, revision);
  const h = useConsulta(historico && can('META_CONSULTAR') ? '/metas' : null);
  if (integral && can("SEGUIMIENTO_CONSULTAR")) return <SeguimientoIntegral cerrar={() => setIntegral(false)} />;
  if (seleccion) return <DetalleSeguimiento key={`${seleccion.tipo}-${seleccion.indicador}-${seleccion.anio}`} meta={seleccion} cerrar={() => { setSeleccion(null); setRevision(x => x + 1); }} />;
  return <main className="space-y-4">
    <header className="sp-hero"><small>Seguimiento institucional</small><h1>Metas y seguimiento físico</h1><p>Resultados de indicadores institucionales y de inversión.</p></header>
    <Panel>
      <div className="flex flex-wrap gap-2">
        {can("SEGUIMIENTO_CONSULTAR") && <button className={btn} onClick={() => setIntegral(true)}>Seguimiento integral</button>}
        {can('SEGUIMIENTO_CONSULTAR') && <button className={btn} onClick={() => setHistorico(false)}>Metas programadas</button>}
        {can('META_CONSULTAR') && <button className={btn} onClick={() => setHistorico(true)}>Metas históricas</button>}
      </div>
      {historico ? <>
        <p className="text-sm">Registros anteriores conservados en modo consulta.</p>
        <Estado p={h}/>
        <Tabla headers={['Descripción','Unidad','Inicial','Objetivo']}>
          {h.data?.slice(pagina*10,pagina*10+10).map(r => <tr key={r.idMeta}><Celda>{r.descripcion}</Celda><Celda>{r.unidadMedida}</Celda><Celda>{r.valorInicial}</Celda><Celda>{r.valorObjetivo}</Celda></tr>)}
        </Tabla>
        <div className="flex items-center gap-2"><button className={btn} disabled={!pagina} onClick={() => setPagina(x=>x-1)}>Anterior</button>{pagina+1}<button className={btn} disabled={(pagina+1)*10 >= (h.data?.length||0)} onClick={() => setPagina(x=>x+1)}>Siguiente</button></div>
      </> : <>
        <div className="grid sm:grid-cols-2 gap-3">
          <input className={field} aria-label="Buscar indicador" placeholder="Buscar indicador o instrumento" value={buscar} onChange={e=>setBuscar(e.target.value)}/>
          <select className={field} aria-label="Tipo de indicador" value={tipo} onChange={e=>setTipo(e.target.value)}><option value="">Todos</option><option>OEI</option><option>PROGRAMA</option><option>PROYECTO</option></select>
        </div>
        <Estado p={p}/>
        <Tabla headers={['Instrumento / indicador','Año','Meta','Validado','Estado','Acción']}>
          {p.data?.content?.map(r=><tr key={`${r.tipo}-${r.indicador}-${r.anio}`}>
            <Celda><small>{r.tipo} · {r.instrumento}</small><div className="font-medium">{r.nombre}</div></Celda><Celda>{r.anio}</Celda><Celda>{r.objetivo} {r.unidad}</Celda><Celda>{r.validado ?? '—'}</Celda><Celda>{r.estado || 'PENDIENTE'}</Celda>
            <Celda>{(r.reporte || can('SEGUIMIENTO_REGISTRAR_AVANCE')) && <button className={btn} onClick={()=>setSeleccion(r)}>{r.reporte?'Consultar':'Registrar'}</button>}</Celda>
          </tr>)}
        </Tabla><Pie p={p}/>
      </>}
    </Panel>
  </main>;
}
