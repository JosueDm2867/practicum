export const menu = [
  {to:"/reportes",label:"Reportes y auditoría",group:"Control",description:"Reportes y trazabilidad",icon:"chart",soloAdmin:false,permisos:["REPORTE_CONSULTAR","AUDITORIA_CONSULTAR"],adminAlternativo:false},
 {to:"/foda",label:"Análisis FODA",group:"Planificación",description:"Diagnóstico, MEFI, MEFE y estrategias",icon:"target",soloAdmin:false,permisos:["FODA_CONSULTAR"],adminAlternativo:false},
 {to:"/ods",label:"Objetivos de Desarrollo Sostenible",group:"Planificación",description:"Agenda 2030, metas e indicadores",icon:"target",soloAdmin:false,permisos:["ODS_CONSULTAR"],adminAlternativo:false},
 {to:"/pnd",label:"Plan Nacional de Desarrollo",group:"Planificación",description:"Consultar y gestionar el PND",icon:"target",soloAdmin:false,permisos:["PND_CONSULTAR"],adminAlternativo:false},
  {to:"/clasificacion-sectorial",label:"Clasificación sectorial",group:"Configuración institucional",description:"Macrosectores, sectores y subsectores",icon:"building",soloAdmin:false,permisos:["CLASIFICACION_CONSULTAR","ENTIDAD_CONSULTAR"],adminAlternativo:true},
  {
    "to": "/usuarios",
    "label": "Usuarios",
    "group": "Administración",
    "description": "Gestionar cuentas de acceso",
    "icon": "users",
    "soloAdmin": true,
    "permisos": [],
    "adminAlternativo": false
  },
  {
    "to": "/roles",
    "label": "Roles y permisos",
    "group": "Administración",
    "description": "Configurar funcionalidades por rol",
    "icon": "shield",
    "soloAdmin": true,
    "permisos": [],
    "adminAlternativo": false
  },
  {
    "to": "/entidades",
    "label": "Entidades públicas",
    "group": "Configuración institucional",
    "description": "Consultar instituciones públicas",
    "icon": "building",
    "soloAdmin": false,
    "permisos": [
      "ENTIDAD_CONSULTAR"
    ],
    "adminAlternativo": true
  },
  {
    "to": "/unidades",
    "label": "Unidades organizacionales",
    "group": "Configuración institucional",
    "description": "Gestionar estructura institucional",
    "icon": "building",
    "soloAdmin": true,
    "permisos": [],
    "adminAlternativo": false
  },
  {
    "to": "/objetivos",
    "label": "Objetivos estratégicos",
    "group": "Planificación",
    "description": "Consultar objetivos de planificación",
    "icon": "target",
    "soloAdmin": false,
    "permisos": [
      "OEI_CONSULTAR"
    ],
    "adminAlternativo": false
  },
  {
    "to": "/planes",
    "label": "Planes institucionales",
    "group": "Planificación",
    "description": "Consultar planificación institucional",
    "icon": "file",
    "soloAdmin": false,
    "permisos": [
      "PLAN_CONSULTAR"
    ],
    "adminAlternativo": false
  },
  {
    "to": "/programas",
    "label": "Programas",
    "group": "Planificación",
    "description": "Consultar programas institucionales",
    "icon": "file",
    "soloAdmin": false,
    "permisos": [
      "PROGRAMA_CONSULTAR"
    ],
    "adminAlternativo": false
  },
  {
    "to": "/metas",
    "label": "Metas",
    "group": "Planificación",
    "description": "Consultar metas institucionales",
    "icon": "target",
    "soloAdmin": false,
    "permisos": [
      "META_CONSULTAR"
    ],
    "adminAlternativo": false
  },
  {
    "to": "/proyectos",
    "label": "Proyectos de inversión",
    "group": "Inversión",
    "description": "Consultar proyectos de inversión",
    "icon": "chart",
    "soloAdmin": false,
    "permisos": [
      "PROYECTO_CONSULTAR"
    ],
    "adminAlternativo": false
  },
  {
    "to": "/presupuesto",
    "label": "Presupuesto",
    "group": "Inversión",
    "description": "Consultar presupuesto",
    "icon": "chart",
    "soloAdmin": false,
    "permisos": [
      "PRESUPUESTO_CONSULTAR"
    ],
    "adminAlternativo": false
  },
  {
    "to": "/actividades",
    "label": "Actividades operativas",
    "group": "Planificación",
    "description": "Consultar actividades operativas",
    "icon": "file",
    "soloAdmin": false,
    "permisos": [
      "ACTIVIDAD_CONSULTAR"
    ],
    "adminAlternativo": false
  },
  {
    "to": "/reporte-usuarios",
    "label": "Reporte de usuarios",
    "group": "Administración",
    "description": "Consultar reporte de cuentas",
    "icon": "chart",
    "soloAdmin": true,
    "permisos": [],
    "adminAlternativo": false
  }
];
export const autorizado = (usuario, regla) => {
  if (!usuario || !regla) return false;
  const admin = usuario.codigoRol === "ADMIN";
  if (regla.soloAdmin) return admin;
  if (regla.adminAlternativo && admin) return true;
  return (regla.permisos || []).some(p => usuario.permisos?.includes(p));
};
export const menuVisible = usuario => menu.filter(m => autorizado(usuario, m));
export const reglaRuta = (ruta) => {
  const base = menu.find(m => m.to === '/' + ruta.split('/')[1]);
  if (!base) return null;
  if (ruta === base.to) return base;
  if (base.soloAdmin || base.to === '/entidades') return {soloAdmin:true};
  const prefijos = {planes:'PLAN', programas:'PROGRAMA', metas:'META', proyectos:'PROYECTO', presupuesto:'PRESUPUESTO', actividades:'ACTIVIDAD'};
  const partes = ruta.split('/');
  const prefijo = partes[1] === 'objetivos' ? ({pnd:'PND',ods:'ODS',estrategicos:'OEI'})[partes[2]] : prefijos[partes[1]];
  if (!prefijo) return null;
  return {permisos:[prefijo + (partes.includes('editar') ? '_EDITAR' : '_CREAR')]};
};
