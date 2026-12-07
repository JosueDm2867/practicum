import React, { useState } from 'react';
import api from '../../config/api';
import { useAuth } from '../../components/AuthProvider';
import { Campo, field, btn, primary, Tabla, Celda, usePagina, useConsulta, Pie, Estado, mensaje, dec } from './comun';

export default function ControlPresupuesto({ id, estado, actualizar }) {
  const { tienePermiso: can } = useAuth();
  const [tab, setTab] = useState('revision');
  const [rev, setRev] = useState(0);
  const [error, setError] = useState('');
  const [busy, setBusy] = useState(false);
  const [motivo, setMotivo] = useState('');
  const [partida, setPartida] = useState('');
  const [monto, setMonto] = useState('');
  const [tipo, setTipo] = useState('COMPROMISO');
  const [referencia, setReferencia] = useState('');
  const [fecha, setFecha] = useState('');
  const base = `/presupuesto/gestion/${id}`;
  const saldos = usePagina(`${base}/control/saldos`, {}, rev);
  const totales = useConsulta(`${base}/control/totales`, {}, rev);
  const registros = usePagina(['reformas','movimientos'].includes(tab) ? `${base}/control/${tab}` : null, {}, rev);
  const aprobado = estado === 'APROBADO';
  const permiso = p => can(`PRESUPUESTO_${p}`);
  async function enviar(path, body) {
    setBusy(true); setError('');
    try {
      await api.post(`${base}/${path}`, body);
      setMotivo(''); setMonto(''); setReferencia('');
      setRev(x => x + 1); actualizar();
    } catch (e) { setError(mensaje(e)); }
    finally { setBusy(false); }
  }
  const acciones = [
    ['ENVIAR', 'Enviar a revisión', ['BORRADOR','OBSERVADO'].includes(estado)],
    ['REVISAR', 'Marcar revisado', estado === 'EN_REVISION'],
    ['OBSERVAR', 'Devolver con observaciones', (estado === 'EN_REVISION' && permiso('REVISAR')) || (estado === 'REVISADO' && permiso('APROBAR'))],
    ['APROBAR', 'Aprobar presupuesto', estado === 'REVISADO']
  ];
  const t = totales.data;
  return <section className="border rounded-xl p-4 space-y-4">
    <h3 className="text-lg font-bold text-slate-800">Control financiero</h3>
    <Estado p={totales}/>
    {t && <><div className="grid grid-cols-2 lg:grid-cols-5 gap-2">
      {['inicial','codificado','comprometido','devengado','pagado'].map(k => <div className="border rounded p-3" key={k}><small className="capitalize">{k}</small><p className="font-bold">$ {dec(t[k])}</p></div>)}
    </div><p>Ejecución por devengado: {Number(t.codificado)>0 ? dec(Number(t.devengado)*100/Number(t.codificado)) : '0.00'}%</p></>}
    <div className="flex flex-wrap gap-2">{[['revision','Revisión'],['reformas','Reformas'],['movimientos','Ejecución'],['viabilidad','Viabilidad']].map(([k,n]) => <button key={k} className={tab===k?primary:btn} onClick={()=>{setTab(k);setError('');setMotivo('');setMonto('');}}>{n}</button>)}</div>
    {error && <p role="alert" className="text-red-700">{error}</p>}
    {tab==='revision' && <><p>Estado: <strong>{estado}</strong></p><Campo label="Motivo (obligatorio al observar)"><textarea className={field} value={motivo} onChange={e=>setMotivo(e.target.value)} maxLength={2000}/></Campo><div className="flex flex-wrap gap-2">{acciones.filter(([k,,ok])=>ok&&permiso(k)).map(([k,n])=><button key={k} disabled={busy||(k==='OBSERVAR'&&!motivo.trim())} className={primary} onClick={()=>{if(window.confirm(n+'?'))enviar('flujo',{accion:k,motivo});}}>{n}</button>)}</div></>}
    {['reformas','movimientos'].includes(tab) && <>
      <p className="text-sm text-slate-600">Los registros no realizan pagos ni autorizan inversión. Selecciona una partida para operar.</p>
      <Estado p={saldos}/><Tabla headers={['Actividad / período','Codificado','Comprometido','Devengado','Pagado','Selección']}>{saldos.data?.content?.map(x=><tr key={x.id}><Celda>{x.actividad} · {x.anio}/{x.mes||'Anual'}<br/>{x.fuente} / {x.grupo}</Celda>{['codificado','comprometido','devengado','pagado'].map(k=><Celda key={k}>{dec(x[k])}</Celda>)}<Celda><button className={String(x.id)===partida?primary:btn} onClick={()=>setPartida(String(x.id))}>Elegir</button></Celda></tr>)}</Tabla><Pie p={saldos}/>
      {aprobado && permiso(tab==='reformas'?'REFORMAR':'EJECUTAR') && <form className="space-y-3 border rounded p-3" onSubmit={e=>{e.preventDefault();enviar(tab,tab==='reformas'?{partida:Number(partida),monto,motivo}:{partida:Number(partida),tipo,monto,referencia,fecha});}}>
        <p>Partida seleccionada: {partida||'Ninguna'}</p><Campo label="Monto USD"><input className={field} type="number" step="0.01" min={tab==='movimientos'?'0.01':undefined} required value={monto} onChange={e=>setMonto(e.target.value)}/></Campo>
        {tab==='reformas'?<Campo label="Justificación (importe negativo para disminución)"><textarea required className={field} value={motivo} onChange={e=>setMotivo(e.target.value)} maxLength={2000}/></Campo>:<><Campo label="Tipo"><select className={field} value={tipo} onChange={e=>setTipo(e.target.value)}>{['COMPROMISO','DEVENGADO','PAGO'].map(k=><option key={k}>{k}</option>)}</select></Campo><Campo label="Referencia documental"><input required className={field} value={referencia} maxLength={150} onChange={e=>setReferencia(e.target.value)}/></Campo><Campo label="Fecha del movimiento"><input required type="date" className={field} value={fecha} onChange={e=>setFecha(e.target.value)}/></Campo></>}
        <button disabled={busy||!partida||!Number(monto)} className={primary}>Registrar {tab==='reformas'?'solicitud':'movimiento'}</button>
      </form>}
      <Estado p={registros}/><Tabla headers={tab==='reformas'?['Partida','Monto','Motivo','Estado','Resolución']:['Partida','Tipo','Monto','Referencia','Fecha']}>{registros.data?.content?.map(x=><tr key={x.id}><Celda>{x.id_partida}</Celda>{tab==='reformas'?<><Celda>{dec(x.monto)}</Celda><Celda>{x.motivo}</Celda><Celda>{x.estado}</Celda><Celda>{x.resolucion}{aprobado&&permiso('REFORMA_APROBAR')&&x.estado==='SOLICITADA'&&<div className="flex flex-wrap gap-1">{['APROBADA','RECHAZADA'].map(k=><button key={k} className={btn} disabled={busy} onClick={()=>{const m=window.prompt('Motivo de resolución');if(m?.trim())enviar(`reformas/${x.id}`,{accion:k,motivo:m});}}>{k==='APROBADA'?'Aprobar':'Rechazar'}</button>)}</div>}</Celda></>:<><Celda>{x.tipo}</Celda><Celda>{dec(x.monto)}</Celda><Celda>{x.referencia}</Celda><Celda>{x.fecha_movimiento}</Celda></>}</tr>)}</Tabla><Pie p={registros}/>
    </>}
    {tab==='viabilidad'&&<Viabilidad/>}
  </section>;
}

function Viabilidad(){
  const [inversion,I]=useState('250000');
  const [tasa,T]=useState('10');
  const [filas,F]=useState([{beneficio:'100000',costo:'20000'},{beneficio:'120000',costo:'20000'},{beneficio:'150000',costo:'20000'}]);
  const n=Number(inversion),r=Number(tasa)/100;
  const ok=inversion!==''&&tasa!==''&&Number.isFinite(n)&&n>0&&Number.isFinite(r)&&r>=0&&filas.every(x=>['beneficio','costo'].every(k=>x[k]!==''&&Number.isFinite(Number(x[k]))&&Number(x[k])>=0));
  const fl=filas.map(x=>Number(x.beneficio)-Number(x.costo));
  const vp=(values,rate)=>values.reduce((a,v,i)=>a+v/(1+rate)**(i+1),0);
  const van=vp(fl,r)-n,bc=vp(filas.map(x=>Number(x.beneficio)),r)/(n+vp(filas.map(x=>Number(x.costo)),r));
  let tir=null;
  if(ok&&fl.every(x=>x>=0)&&fl.some(x=>x>0)){
    let lo=-0.999999,hi=1;
    while(vp(fl,hi)>n&&hi<1e8)hi*=2;
    if(vp(fl,lo)>=n&&vp(fl,hi)<=n){for(let i=0;i<100;i++){const mid=(lo+hi)/2;if(vp(fl,mid)>n)lo=mid;else hi=mid;}tir=(lo+hi)*50;}
  }
  return <div className="space-y-3"><h4 className="font-bold">Simulación de viabilidad financiera</h4><p className="text-sm">Flujos anuales al cierre del período. No se guardan ni sustituyen un estudio de viabilidad. TIR solo para flujos convencionales.</p><Campo label="Inversión inicial"><input className={field} type="number" min="0.01" value={inversion} onChange={e=>I(e.target.value)}/></Campo><Campo label="Tasa de descuento (%)"><input className={field} type="number" min="0" value={tasa} onChange={e=>T(e.target.value)}/></Campo>{filas.map((x,i)=><div className="grid grid-cols-2 gap-2" key={i}><Campo label={`Año ${i+1}: beneficios`}><input className={field} type="number" min="0" value={x.beneficio} onChange={e=>F(a=>a.map((z,j)=>j===i?{...z,beneficio:e.target.value}:z))}/></Campo><Campo label="Costos"><input className={field} type="number" min="0" value={x.costo} onChange={e=>F(a=>a.map((z,j)=>j===i?{...z,costo:e.target.value}:z))}/></Campo></div>)}<button className={btn} disabled={filas.length>=30} onClick={()=>F(a=>[...a,{beneficio:'0',costo:'0'}])}>Añadir año</button><button className={btn} disabled={filas.length<=1} onClick={()=>F(a=>a.slice(0,-1))}>Quitar último año</button>{ok?<div className="grid sm:grid-cols-3 gap-2"><p>VAN: <strong>$ {dec(van)}</strong></p><p>TIR: <strong>{tir===null?'No determinada':dec(tir)+'%'}</strong></p><p>B/C: <strong>{dec(bc)}</strong></p></div>:<p>Revisa los valores.</p>}</div>;
}
