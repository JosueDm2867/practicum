import React, { useEffect, useState } from "react";
import api from "../../config/api";
import { useAuth } from "../../components/AuthProvider";
import Paginacion from "../../components/ui/Paginacion";

// 1. Constantes y funciones auxiliares

const niveles = ["objetivos", "metas", "indicadores"];
const nombres = ["Objetivos ODS", "Metas ODS", "Indicadores ODS"];

const mensaje = (error) =>
  error.response?.data?.mensaje ||
  (error.response?.status === 403
    ? "No tienes autorización para esta operación."
    : "No se pudo completar la operación.");

const vacio = {
  codigo: "",
  nombre: "",
  descripcion: "",
  padre: "",
  inicio: "",
  fin: "",
  anio: 2030
};

const colores = [
  "#E5243B", "#DDA63A", "#4C9F38", "#C5192D",
  "#FF3A21", "#26BDE2", "#FCC30B", "#A21942",
  "#FD6925", "#DD1367", "#FD9D24", "#BF8B2E",
  "#3F7E44", "#0A97D9", "#56C02B", "#00689D",
  "#19486A"
];

// 2. Selector de registros superiores con búsqueda y paginación

function Superior({ nivel, value, onChange, disabled, prefijo = "ods" }) {
  const [buscar, setBuscar] = useState("");
  const [pagina, setPagina] = useState(0);
  const [datos, setDatos] = useState({ content: [] });
  const [error, setError] = useState("");

  useEffect(() => {
    let activo = true;

    api.get(`/${prefijo}/${nivel}`, {
      params: { buscar, estado: "ACTIVO", page: pagina, size: 5 }
    })
      .then((respuesta) => {
        if (activo) {
          setDatos(respuesta.data);
          setError("");
        }
      })
      .catch((error) => {
        if (activo) setError(mensaje(error));
      });

    return () => {
      activo = false;
    };
  }, [nivel, buscar, pagina, prefijo]);

  return (
    <div>
      <input
        className="sp-field"
        placeholder="Buscar registro superior"
        value={buscar}
        onChange={(e) => {
          setBuscar(e.target.value);
          setPagina(0);
        }}
        disabled={disabled}
      />

      {error && <p role="alert">{error}</p>}

      <select
        className="sp-field"
        value={value}
        onChange={(e) => onChange(e.target.value)}
        disabled={disabled}
        required
      >
        <option value="">Seleccione...</option>

        {value && !datos.content.some((registro) =>
          String(registro.id) === String(value)
        ) && (
          <option value={value}>Registro seleccionado #{value}</option>
        )}

        {datos.content.map((registro) => (
          <option key={registro.id} value={registro.id}>
            {registro.codigo} · {registro.nombre}
          </option>
        ))}
      </select>

      <div className="sp-actions">
        <button
          type="button"
          disabled={pagina === 0 || disabled}
          onClick={() => setPagina(pagina - 1)}
        >
          Anterior
        </button>

        <span>
          Página {pagina + 1} de {Math.max(1, datos.totalPages || 0)}
        </span>

        <button
          type="button"
          disabled={pagina + 1 >= (datos.totalPages || 0) || disabled}
          onClick={() => setPagina(pagina + 1)}
        >
          Siguiente
        </button>
      </div>
    </div>
  );
}

// 3. Catálogo de objetivos, metas e indicadores ODS

function CatalogoODS() {
  const { tienePermiso } = useAuth();

  // Navegación, filtros y paginación
  const [indice, setIndice] = useState(0);
  const [buscar, setBuscar] = useState("");
  const [estado, setEstado] = useState("");
  const [pagina, setPagina] = useState(0);
  const [tamano, setTamano] = useState(10);

  const [datos, setDatos] = useState({
    content: [],
    totalPages: 0,
    totalElements: 0
  });

  // Formulario y estados de control
  const [formulario, setFormulario] = useState(null);
  const [error, setError] = useState("");
  const [exito, setExito] = useState("");
  const [ocupado, setOcupado] = useState(false);
  const [cargando, setCargando] = useState(true);
  const [revision, setRevision] = useState(0);

  const nivel = niveles[indice];
  const url = `/ods/${nivel}`;

  // Consultar registros del backend
  useEffect(() => {
    let activo = true;
    setCargando(true);
    setError("");

    api.get(url, {
      params: { buscar, estado, page: pagina, size: tamano }
    })
      .then((respuesta) => {
        if (activo) {
          setDatos(respuesta.data);

          if (pagina >= respuesta.data.totalPages && pagina > 0) {
            setPagina(Math.max(0, respuesta.data.totalPages - 1));
          }
        }
      })
      .catch((error) => {
        if (activo) {
          setError(mensaje(error));
          setDatos({ content: [], totalPages: 0, totalElements: 0 });
        }
      })
      .finally(() => {
        if (activo) setCargando(false);
      });

    return () => {
      activo = false;
    };
  }, [url, buscar, estado, pagina, tamano, revision]);

  // Actualizar los campos del formulario
  const cambiarCampo = (campo, valor) => {
    setFormulario((anterior) => ({ ...anterior, [campo]: valor }));
  };

  // Crear o actualizar un registro
  async function guardarRegistro(e) {
    e.preventDefault();
    setOcupado(true);
    setError("");
    setExito("");

    try {
      const body = {
        codigo: formulario.codigo,
        nombre: formulario.nombre,
        descripcion: formulario.descripcion,
        padre: indice ? Number(formulario.padre) : null,
        inicio: indice === 0 ? Number(formulario.inicio) : null,
        fin: indice === 0 ? Number(formulario.fin) : null,
        anio: indice === 0 ? 2030 : null
      };

      if (formulario.id) {
        await api.put(`${url}/${formulario.id}`, body);
      } else {
        await api.post(url, body);
      }

      setFormulario(null);
      setExito("Registro guardado.");
      setRevision((valor) => valor + 1);
    } catch (error) {
      setError(mensaje(error));
    } finally {
      setOcupado(false);
    }
  }

  // Activar o desactivar un registro
  async function cambiarEstado(registro) {
    if (!window.confirm(`¿Cambiar estado de ${registro.nombre}?`)) return;

    setOcupado(true);
    setError("");
    setExito("");

    try {
      await api.patch(`${url}/${registro.id}/estado`, {
        estado: registro.estado === "ACTIVO" ? "INACTIVO" : "ACTIVO"
      });

      setExito("Estado actualizado.");
      setRevision((valor) => valor + 1);
    } catch (error) {
      setError(mensaje(error));
    } finally {
      setOcupado(false);
    }
  }

  // Interfaz del catálogo
  return (
    <div>
      <div className="sp-hero">
        <small>Agenda 2030</small>
        <h1>Objetivos de Desarrollo Sostenible</h1>
        <p>Consulta y gestiona el catálogo global, sus metas e indicadores.</p>
      </div>

      <div className="sp-title">
        <h2>{nombres[indice]}</h2>

        {tienePermiso("ODS_CREAR") && !formulario && (
          <button
            className="sp-btn"
            onClick={() => {
              setFormulario({ ...vacio });
              setError("");
              setExito("");
            }}
          >
            Nuevo registro
          </button>
        )}
      </div>

      <div className="sp-panel">
        {/* Navegación entre los tres niveles */}
        <div className="sp-controls" role="group" aria-label="Catálogos ODS">
          {nombres.map((nombre, posicion) => (
            <button
              key={nombre}
              disabled={ocupado}
              className={`sp-btn ${indice === posicion ? "" : "secondary"}`}
              aria-pressed={indice === posicion}
              onClick={() => {
                setIndice(posicion);
                setFormulario(null);
                setPagina(0);
                setBuscar("");
                setEstado("");
                setExito("");
              }}
            >
              {nombre}
            </button>
          ))}
        </div>

        {error && <div role="alert" className="sp-error">{error}</div>}
        {exito && <div role="status" className="sp-success">{exito}</div>}

        {formulario ? (
          /* Formulario de creación y edición */
          <form className="sp-form" onSubmit={guardarRegistro}>
            <h3>{formulario.id ? "Editar" : "Crear"} registro</h3>

            {indice > 0 && (
              <label>
                Registro superior *
                <Superior
                  key={nivel}
                  nivel={niveles[indice - 1]}
                  value={formulario.padre ?? ""}
                  onChange={(valor) => cambiarCampo("padre", valor)}
                  disabled={ocupado || Boolean(formulario.id && formulario.padreOriginal)}
                />
              </label>
            )}

            <label>
              Código *
              <input
                className="sp-field"
                required
                maxLength={50}
                value={formulario.codigo ?? ""}
                onChange={(e) => cambiarCampo("codigo", e.target.value)}
              />
            </label>

            <label>
              Nombre *
              <input
                className="sp-field"
                required
                maxLength={255}
                value={formulario.nombre ?? ""}
                onChange={(e) => cambiarCampo("nombre", e.target.value)}
              />
            </label>

            <label>
              Descripción
              <textarea
                className="sp-field"
                maxLength={indice === 0 ? 255 : undefined}
                value={formulario.descripcion ?? ""}
                onChange={(e) => cambiarCampo("descripcion", e.target.value)}
              />
            </label>

            {indice === 0 && (
              <label>
                Año *
                <input
                  className="sp-field"
                  type="number"
                  min="2030"
                  max="2030"
                  readOnly
                  required
                  value={formulario.anio ?? ""}
                  onChange={(e) => cambiarCampo("anio", e.target.value)}
                />
              </label>
            )}

            <div className="sp-actions">
              <button className="sp-btn" type="submit" disabled={ocupado}>
                Guardar
              </button>
              <button
                type="button"
                className="sp-btn secondary"
                disabled={ocupado}
                onClick={() => {
                  setFormulario(null);
                  setError("");
                }}
              >
                Cancelar
              </button>
            </div>
          </form>
        ) : (
          <>
            {/* Búsqueda y filtros */}
            <div className="sp-controls">
              <input
                aria-label="Buscar"
                placeholder="Buscar código o nombre"
                value={buscar}
                onChange={(e) => {
                  setBuscar(e.target.value);
                  setPagina(0);
                }}
              />
              <select
                aria-label="Estado"
                value={estado}
                onChange={(e) => {
                  setEstado(e.target.value);
                  setPagina(0);
                }}
              >
                <option value="">Todos los estados</option>
                <option>ACTIVO</option>
                <option>INACTIVO</option>
              </select>
            </div>

            {/* Tabla de registros */}
            {cargando ? (
              <p role="status">Cargando registros…</p>
            ) : (
              <div className="sp-table-wrap">
                <table className="sp-table">
                  <thead>
                    <tr>
                      <th>Código</th>
                      <th>Nombre y descripción</th>
                      <th>{indice === 0 ? "Horizonte" : "Superior"}</th>
                      <th>Estado</th>
                      <th>Acciones</th>
                    </tr>
                  </thead>
                  <tbody>
                    {datos.content.map((registro) => (
                      <tr key={registro.id}>
                        <td>{registro.codigo}</td>
                        <td>
                          <strong>{registro.nombre}</strong>
                          <small>{registro.descripcion}</small>
                        </td>
                        <td>
                          {indice === 0
                            ? registro.anio
                            : registro.padre
                              ? `#${registro.padre}`
                              : "Sin clasificar"}
                        </td>
                        <td>
                          <span className={`sp-state ${registro.estado === "ACTIVO" ? "" : "off"}`}>
                            {registro.estado}
                          </span>
                        </td>
                        <td>
                          <div className="sp-actions">
                            {tienePermiso("ODS_EDITAR") && (
                              <button
                                className="sp-btn secondary"
                                onClick={() => {
                                  setFormulario({
                                    ...registro,
                                    padre: registro.padre ?? "",
                                    padreOriginal: registro.padre
                                  });
                                  setError("");
                                }}
                              >
                                Editar
                              </button>
                            )}
                            {tienePermiso("ODS_DESACTIVAR") && (
                              <button
                                className="sp-btn secondary"
                                disabled={ocupado}
                                onClick={() => cambiarEstado(registro)}
                              >
                                {registro.estado === "ACTIVO" ? "Desactivar" : "Activar"}
                              </button>
                            )}
                          </div>
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
                {!datos.content.length && <p>No hay registros.</p>}
              </div>
            )}

            <Paginacion
              page={pagina}
              size={tamano}
              totalPages={datos.totalPages}
              totalElements={datos.totalElements}
              onPage={setPagina}
              onSize={(valor) => {
                setTamano(valor);
                setPagina(0);
              }}
            />
          </>
        )}
      </div>
    </div>
  );
}

// 4. Alineaciones de objetivos ODS con el PND

function Alineaciones() {
  const { tienePermiso } = useAuth();
  const [objetivoODS, setObjetivoODS] = useState("");
  const [objetivoPND, setObjetivoPND] = useState("");
  const [alineaciones, setAlineaciones] = useState({
    content: [],
    totalPages: 0,
    totalElements: 0
  });
  const [pagina, setPagina] = useState(0);
  const [tamano, setTamano] = useState(10);
  const [error, setError] = useState("");
  const [ocupado, setOcupado] = useState(false);
  const [revision, setRevision] = useState(0);

  // Consultar las alineaciones existentes
  useEffect(() => {
    let activo = true;

    api.get("/ods/alineaciones", {
      params: { page: pagina, size: tamano }
    })
      .then((respuesta) => {
        if (activo) {
          setAlineaciones(respuesta.data);
          if (pagina > 0 && pagina >= respuesta.data.totalPages) {
            setPagina(Math.max(0, respuesta.data.totalPages - 1));
          }
        }
      })
      .catch((error) => {
        if (activo) setError(mensaje(error));
      });

    return () => {
      activo = false;
    };
  }, [pagina, tamano, revision]);

  // Crear una alineación
  async function guardarAlineacion(e) {
    e.preventDefault();
    setOcupado(true);
    setError("");

    try {
      await api.post("/ods/alineaciones", {
        idOds: Number(objetivoODS),
        idPnd: Number(objetivoPND)
      });
      setObjetivoODS("");
      setObjetivoPND("");
      setRevision((valor) => valor + 1);
    } catch (error) {
      setError(mensaje(error));
    } finally {
      setOcupado(false);
    }
  }

  // Retirar una alineación
  async function retirarAlineacion(id) {
    if (!window.confirm("¿Retirar alineación?")) return;
    setOcupado(true);
    setError("");

    try {
      await api.delete(`/ods/alineaciones/${id}`);
      setRevision((valor) => valor + 1);
    } catch (error) {
      setError(mensaje(error));
    } finally {
      setOcupado(false);
    }
  }

  return (
    <div className="sp-panel">
      <h2>Alineaciones con PND</h2>
      {error && <p className="sp-error" role="alert">{error}</p>}

      {tienePermiso("ODS_ALINEAR") && (
        <form className="sp-form" onSubmit={guardarAlineacion}>
          <label>
            Objetivo ODS
            <Superior
              nivel="objetivos"
              value={objetivoODS}
              onChange={setObjetivoODS}
              disabled={ocupado}
            />
          </label>
          <label>
            Objetivo PND
            <Superior
              nivel="objetivos"
              prefijo="pnd"
              value={objetivoPND}
              onChange={setObjetivoPND}
              disabled={ocupado}
            />
          </label>
          <button
            className="sp-btn"
            disabled={ocupado || !objetivoODS || !objetivoPND}
          >
            Vincular
          </button>
        </form>
      )}

      <div className="sp-table-wrap">
        <table className="sp-table">
          <thead>
            <tr>
              <th>ODS</th>
              <th>PND</th>
              <th>Acciones</th>
            </tr>
          </thead>
          <tbody>
            {alineaciones.content.map((registro) => (
              <tr key={registro.id}>
                <td>{registro.ods}</td>
                <td>{registro.pnd}</td>
                <td>
                  {tienePermiso("ODS_ALINEAR") && (
                    <button
                      className="sp-btn secondary"
                      disabled={ocupado}
                      onClick={() => retirarAlineacion(registro.id)}
                    >
                      Retirar
                    </button>
                  )}
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>

      <Paginacion
        page={pagina}
        size={tamano}
        totalPages={alineaciones.totalPages}
        totalElements={alineaciones.totalElements}
        onPage={setPagina}
        onSize={(valor) => {
          setTamano(valor);
          setPagina(0);
        }}
      />
    </div>
  );
}

// 5. Componente principal y vista de tarjetas ODS

export default function ModuloODS() {
  const { tienePermiso } = useAuth();
  const [vista, setVista] = useState("catalogo");
  const [tarjetas, setTarjetas] = useState([]);
  const [error, setError] = useState("");

  // Cargar objetivos activos para la vista de tarjetas
  useEffect(() => {
    if (vista !== "tarjetas") return;
    let activo = true;
    setError("");

    api.get("/ods/objetivos", {
      params: { estado: "ACTIVO", size: 50 }
    })
      .then((respuesta) => {
        if (activo) setTarjetas(respuesta.data.content);
      })
      .catch((error) => {
        if (activo) setError(mensaje(error));
      });

    return () => {
      activo = false;
    };
  }, [vista]);

  return (
    <>
      <div className="sp-controls" role="group" aria-label="Vistas ODS">
        <button className="sp-btn" onClick={() => setVista("catalogo")}>
          Catálogo
        </button>
        <button className="sp-btn secondary" onClick={() => setVista("tarjetas")}>
          17 ODS · tarjetas
        </button>
        {tienePermiso("PND_CONSULTAR") && (
          <button className="sp-btn secondary" onClick={() => setVista("alineaciones")}>
            Alineaciones PND
          </button>
        )}
      </div>

      {vista === "catalogo" ? (
        <CatalogoODS />
      ) : vista === "alineaciones" && tienePermiso("PND_CONSULTAR") ? (
        <Alineaciones />
      ) : (
        <div className="sp-panel">
          <h2>Agenda 2030</h2>
          {error && <p role="alert">{error}</p>}

          {/* Cuadrícula responsiva de objetivos */}
          <div
            style={{
              display: "grid",
              gridTemplateColumns: "repeat(auto-fit, minmax(180px, 1fr))",
              gap: 12
            }}
          >
            {tarjetas.map((registro) => {
              const numero = Number(registro.codigo?.split("-")[1]);

              return (
                <article
                  key={registro.id}
                  style={{
                    background: colores[numero - 1] || "#24558a",
                    color: "#fff",
                    padding: 16,
                    borderRadius: 8,
                    minHeight: 110
                  }}
                >
                  <strong style={{ fontSize: 26 }}>{numero}</strong>
                  <div style={{ background: "inherit", padding: 8, borderRadius: 4 }}>
                    {registro.nombre}
                  </div>
                </article>
              );
            })}
          </div>
        </div>
      )}
    </>
  );
}
