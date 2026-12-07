import React from "react";
import ModuloFoda from "./pages/foda/ModuloFoda.jsx";
import { BrowserRouter as Router, Routes, Route } from "react-router-dom";
import DashboardLayout from "./layouts/DashboardLayout.js";
import Home from "./pages/dashboard/Home.jsx";
import ListaEntidades from "./pages/entidades/ListaEntidades.jsx";
import FormEntidad from "./pages/entidades/FormEntidad.jsx";
import ListaUsuarios from "./pages/usuarios/ListaUsuarios.jsx";
import FormUsuario from "./pages/usuarios/FormUsuario.jsx";
import FormRol from "./pages/roles/FormRol.jsx";
import ListaRoles from "./pages/roles/ListaRoles.jsx";
import ListaUnidades from "./pages/UnidadOrganizacional/ListaUnidades.jsx";
import FormUnidad from "./pages/UnidadOrganizacional/FormUnidad.jsx";
import ModuloPND from "./pages/objetivos/ModuloPND.jsx";
import { Navigate } from "react-router-dom";
import ModuloODS from "./pages/objetivos/ModuloODS.jsx";
import ListaPlanes from "./pages/planInstitucional/ListaPlanes.jsx";
import FormPlan from "./pages/planInstitucional/FormPlan.jsx";
import ListaProgramas from "./pages/programa/ListaProgramas.jsx";
import FormPrograma from "./pages/programa/FormPrograma.jsx";
import ListaMetas from "./pages/metas/ListaMetas.jsx";
import FormMeta from "./pages/metas/FormMeta.jsx";
import ListaPresupuesto from "./pages/presupuesto/ListaPresupuesto.jsx";
import FormPresupuesto from "./pages/presupuesto/FormPresupuesto.jsx";
import ListaProyectos from "./pages/proyectos/ListaProyectos.jsx";
import FormProyecto from "./pages/proyectos/FormProyecto.jsx";
import VistaObjetivos from "./pages/objetivos/VistaObjetivos.jsx";
import ListaActividadOperativa from "./pages/actividadOperativa/ListaActividadOperativa.jsx";
import FormActividadOperativa from "./pages/actividadOperativa/FormActividadOperativa.jsx";
import FormObjetivoEstrategico from "./pages/objetivos/FormObjetivoEstrategico.jsx";
import AuthProvider from "./components/AuthProvider.jsx";
import PermisoProtegido from "./components/PermisoProtegido.jsx";
import { reglaRuta } from "./config/menuConfig";
import ConfigurarPermisos from "./pages/roles/ConfigurarPermisos.jsx";
import "./dashboard.css";
import Clasificacion from "./pages/clasificacion/Clasificacion.jsx";
import ReporteUsuarios from "./pages/reportes/ReporteUsuarios.jsx";
import ReportesAuditoria from "./pages/reportes/ReportesAuditoria.jsx";
import Login from "./components/Login.jsx";


function App() {
  return (
    <AuthProvider>
      <Router>
        <Routes>
          <Route path="/login" element={<Login />} />
          <Route element={<DashboardLayout />}>
            <Route path="/" element={<Home />} />
            <Route path="/clasificacion-sectorial" element={<PermisoProtegido regla={reglaRuta("/clasificacion-sectorial")}><Clasificacion /></PermisoProtegido>} />
            <Route path="/usuarios" element={
              <PermisoProtegido regla={reglaRuta("/usuarios")}><ListaUsuarios /></PermisoProtegido>
            } />
            <Route path="/usuarios/nuevo" element={
              <PermisoProtegido regla={reglaRuta("/usuarios/nuevo")}><FormUsuario /></PermisoProtegido>
            } />
            <Route path="/usuarios/editar/:id" element={
              <PermisoProtegido regla={reglaRuta("/usuarios/editar/:id")}><FormUsuario /></PermisoProtegido>
            } />
            <Route path="/roles" element={
              <PermisoProtegido regla={reglaRuta("/roles")}><ListaRoles /></PermisoProtegido>
            } />
            <Route path="/roles/nuevo" element={
              <PermisoProtegido regla={reglaRuta("/roles/nuevo")}><FormRol /></PermisoProtegido>
            } />
            <Route path="/roles/editar/:id" element={
              <PermisoProtegido regla={reglaRuta("/roles/editar/:id")}><FormRol /></PermisoProtegido>
            } />

            <Route path="/entidades" element={
              <PermisoProtegido regla={reglaRuta("/entidades")}><ListaEntidades /></PermisoProtegido>
            } />
            <Route path="/entidades/nuevo" element={
              <PermisoProtegido regla={reglaRuta("/entidades/nuevo")}><FormEntidad /></PermisoProtegido>
            } />
            <Route path="/entidades/editar/:id" element={
              <PermisoProtegido regla={reglaRuta("/entidades/editar/:id")}><FormEntidad /></PermisoProtegido>
            } />

            <Route path="/unidades" element={
              <PermisoProtegido regla={reglaRuta("/unidades")}><ListaUnidades /></PermisoProtegido>
            } />
            <Route path="/unidades/nueva" element={
              <PermisoProtegido regla={reglaRuta("/unidades/nueva")}><FormUnidad /></PermisoProtegido>
            } />
            <Route path="/unidades/editar/:id" element={
              <PermisoProtegido regla={reglaRuta("/unidades/editar/:id")}><FormUnidad /></PermisoProtegido>
            } />

            <Route path="/planes" element={
              <PermisoProtegido regla={reglaRuta("/planes")}><ListaPlanes /></PermisoProtegido>
            } />
            <Route path="/planes/nuevo" element={
              <PermisoProtegido regla={reglaRuta("/planes/nuevo")}><FormPlan /></PermisoProtegido>
            } />
            <Route path="/planes/editar/:id" element={
              <PermisoProtegido regla={reglaRuta("/planes/editar/:id")}><FormPlan /></PermisoProtegido>
            } />

            <Route path="/programas" element={
              <PermisoProtegido regla={reglaRuta("/programas")}><ListaProgramas /></PermisoProtegido>
            } />
            <Route path="/programas/nuevo" element={
              <PermisoProtegido regla={reglaRuta("/programas/nuevo")}><FormPrograma /></PermisoProtegido>
            } />
            <Route path="/programas/editar/:id" element={
              <PermisoProtegido regla={reglaRuta("/programas/editar/:id")}><FormPrograma /></PermisoProtegido>
            } />

            <Route path="/metas" element={
              <PermisoProtegido regla={reglaRuta("/metas")}><ListaMetas /></PermisoProtegido>
            } />
            <Route path="/metas/nueva" element={
              <PermisoProtegido regla={reglaRuta("/metas/nueva")}><FormMeta /></PermisoProtegido>
            } />
            <Route path="/metas/editar/:id" element={
              <PermisoProtegido regla={reglaRuta("/metas/editar/:id")}><FormMeta /></PermisoProtegido>
            } />

            <Route path="/presupuesto" element={
              <PermisoProtegido regla={reglaRuta("/presupuesto")}><ListaPresupuesto /></PermisoProtegido>
            } />
            <Route path="/presupuesto/nuevo" element={
              <PermisoProtegido regla={reglaRuta("/presupuesto/nuevo")}><FormPresupuesto /></PermisoProtegido>
            } />
            <Route path="/presupuesto/editar/:id" element={
              <PermisoProtegido regla={reglaRuta("/presupuesto/editar/:id")}><FormPresupuesto /></PermisoProtegido>
            } />

            <Route path="/proyectos" element={
              <PermisoProtegido regla={reglaRuta("/proyectos")}><ListaProyectos /></PermisoProtegido>
            } />
            <Route path="/proyectos/nuevo" element={
              <PermisoProtegido regla={reglaRuta("/proyectos/nuevo")}><FormProyecto /></PermisoProtegido>
            } />
            <Route path="/proyectos/editar/:id" element={
              <PermisoProtegido regla={reglaRuta("/proyectos/editar/:id")}><FormProyecto /></PermisoProtegido>
            } />

            <Route path="/foda" element={<PermisoProtegido regla={reglaRuta("/foda")}><ModuloFoda /></PermisoProtegido>} />
            <Route path="/pnd" element={<PermisoProtegido permiso="PND_CONSULTAR"><ModuloPND /></PermisoProtegido>} />
            <Route path="/objetivos/pnd/nuevo" element={<Navigate to="/pnd" replace />} />
            <Route path="/objetivos/pnd/editar/:id" element={<Navigate to="/pnd" replace />} />
            <Route path="/objetivos" element={
              <PermisoProtegido regla={reglaRuta("/objetivos")}><VistaObjetivos /></PermisoProtegido>
            } />


            <Route path="/ods" element={<PermisoProtegido permiso="ODS_CONSULTAR"><ModuloODS /></PermisoProtegido>} />
            <Route path="/objetivos/ods/nuevo" element={<Navigate to="/ods" replace />} />
            <Route path="/objetivos/ods/editar/:id" element={<Navigate to="/ods" replace />} />
            <Route path="/objetivos/estrategicos/nuevo" element={
              <PermisoProtegido regla={reglaRuta("/objetivos/estrategicos/nuevo")}><FormObjetivoEstrategico /></PermisoProtegido>
            } />
            <Route path="/objetivos/estrategicos/editar/:id" element={
              <PermisoProtegido regla={reglaRuta("/objetivos/estrategicos/editar/:id")}><FormObjetivoEstrategico /></PermisoProtegido>
            } />

            <Route path="/actividades" element={
              <PermisoProtegido regla={reglaRuta("/actividades")}><ListaActividadOperativa /></PermisoProtegido>
            } />
            <Route path="/actividades/nueva" element={
              <PermisoProtegido regla={reglaRuta("/actividades/nueva")}><FormActividadOperativa /></PermisoProtegido>
            } />
            <Route path="/actividades/editar/:id" element={
              <PermisoProtegido regla={reglaRuta("/actividades/editar/:id")}><FormActividadOperativa /></PermisoProtegido>
            } />
            <Route path="/reportes" element={<PermisoProtegido permisos={["REPORTE_CONSULTAR", "AUDITORIA_CONSULTAR"]}><ReportesAuditoria /></PermisoProtegido>} />
            <Route path="/reporte-usuarios" element={<PermisoProtegido soloAdmin><ReporteUsuarios /></PermisoProtegido>} />
            <Route path="/roles/:id/permisos" element={<PermisoProtegido soloAdmin><ConfigurarPermisos /></PermisoProtegido>} />
          </Route>
        </Routes>
      </Router>
    </AuthProvider>
  );
}

export default App;
