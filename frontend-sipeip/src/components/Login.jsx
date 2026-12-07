import React, { useState, useContext } from "react";
import { useNavigate } from "react-router-dom";
import { AuthContext } from "./AuthProvider";

const Login = () => {
  const { iniciarSesion, errorSesion } = useContext(AuthContext);
  const [correo, setCorreo] = useState("");
  const [password, setPassword] = useState("");
  const [errorMsg, setErrorMsg] = useState("");
  const [mostrarPassword, setMostrarPassword] = useState(false);
  const [cargando, setCargando] = useState(false);

  const navigate = useNavigate();

  const handleSubmit = async (e) => {
    e.preventDefault();
    if (cargando) return;

    setErrorMsg("");
    setCargando(true);

    try {
      await iniciarSesion(correo.trim(), password);
      navigate("/", { replace: true });
    } catch (err) {
      setErrorMsg(err.response?.status === 401
        ? "Credenciales incorrectas o sesión no válida."
        : "No se pudo iniciar la sesión. Verifique la conexión y el servicio de autenticación.");
    } finally {
      setCargando(false);
    }
  };

  return (
    <div className="min-h-screen relative flex flex-col items-center justify-center bg-slate-100 px-4 py-8 sm:px-8 overflow-hidden">

      <div className="absolute top-0 left-0 w-full h-1.5 flex">
        <div className="w-1/2 bg-yellow-400" />
        <div className="w-1/4 bg-blue-800" />
        <div className="w-1/4 bg-red-600" />
      </div>

      <div className="absolute -top-40 -right-40 w-96 h-96 rounded-full bg-blue-200 opacity-30 blur-3xl" />
      <div className="absolute -bottom-40 -left-40 w-96 h-96 rounded-full bg-cyan-200 opacity-30 blur-3xl" />

      <main className="relative z-10 w-full max-w-6xl bg-white rounded-3xl shadow-xl overflow-hidden grid grid-cols-1 lg:grid-cols-5">

        <section className="relative lg:col-span-2 bg-gradient-to-br from-slate-900 via-blue-900 to-cyan-600 text-white p-6 sm:p-10 lg:p-12 flex flex-col justify-between overflow-hidden">

          {/* Elementos decorativos */}
          <div className="absolute -top-32 -right-32 w-96 h-96 rounded-full border border-white opacity-10" />

          <div className="absolute -top-20 -right-20 w-96 h-96 rounded-full border border-white opacity-10" />

          {/* Identidad SIPEIP */}
          <div className="relative z-10">

            <div className="flex items-center gap-3">

              <svg
                viewBox="0 0 24 24"
                fill="currentColor"
                className="w-10 h-10 text-yellow-400"
                aria-hidden="true"
              >
                <rect x="2" y="15" width="4" height="8" rx="1" />
                <rect x="10" y="9" width="4" height="14" rx="1" />
                <rect x="18" y="2" width="4" height="21" rx="1" />
              </svg>

              <h1 className="text-3xl sm:text-4xl font-bold tracking-tight">
                SIPEIP
              </h1>

            </div>

            <p className="mt-4 text-sm sm:text-base text-blue-100 leading-relaxed">
              Sistema Integrado de Planificación
              e Inversión Pública
            </p>

            <div className="flex w-24 h-1 mt-5 rounded-full overflow-hidden">
              <div className="w-1/2 bg-yellow-400" />
              <div className="w-1/4 bg-blue-400" />
              <div className="w-1/4 bg-red-500" />
            </div>

          </div>

          {/* Contenido visible en escritorio */}
          <div className="relative z-10 hidden lg:block my-12">

            {/* Gráfico decorativo */}
            <div className="p-6 mb-8 rounded-2xl bg-white bg-opacity-10 border border-white border-opacity-20">

              <svg
                viewBox="0 0 280 140"
                className="w-full"
                aria-hidden="true"
              >
                {[35, 65, 95, 125].map((y) => (
                  <line
                    key={y}
                    x1="0"
                    y1={y}
                    x2="280"
                    y2={y}
                    stroke="white"
                    strokeOpacity="0.15"
                  />
                ))}

                {[35, 60, 48, 85, 105, 125].map((h, i) => (
                  <rect
                    key={i}
                    x={i * 46 + 8}
                    y={135 - h}
                    width="28"
                    height={h}
                    rx="4"
                    fill="#67e8f9"
                    opacity="0.45"
                  />
                ))}

                <polyline
                  points="22,100 68,75 114,87 160,50 206,30 252,10"
                  fill="none"
                  stroke="#facc15"
                  strokeWidth="3"
                  strokeLinecap="round"
                  strokeLinejoin="round"
                />
              </svg>

            </div>

            <h2 style={{visibility:"hidden"}} className="text-2xl font-semibold leading-tight mb-4">
                            .
            </h2>

            <p className="text-sm text-blue-100 leading-relaxed">
              Plataforma integrada para la gestión,
              seguimiento y evaluación de la planificación
              e inversión pública del Ecuador.
            </p>

            <div className="flex flex-wrap gap-2 mt-6">
              {["Planificación", "Inversión", "Seguimiento"].map(
                (item) => (
                  <span
                    key={item}
                    className="px-3 py-1.5 text-xs rounded-full bg-white bg-opacity-10 border border-white border-opacity-20"
                  >
                    {item}
                  </span>
                )
              )}
            </div>

          </div>

          

        </section>

        <section className="lg:col-span-3 p-6 sm:p-10 lg:p-14 flex flex-col justify-center">

          {/* Logos institucionales */}
          <div className="flex flex-wrap items-center justify-center gap-4 mb-10">

            <img
              src="images/logo-ecuador-1.jpeg"
              alt="República del Ecuador"
              className="h-14 sm:h-16 max-w-full object-contain"
            />

            <div className="hidden sm:block h-12 w-px bg-slate-200" />

            <img
              src="images/logo-planificacion.jpeg"
              alt="Secretaría Nacional de Planificación"
              className="h-12 sm:h-16 max-w-full object-contain"
            />

          </div>

          <div className="mb-8">

            <span className="text-xs font-semibold tracking-widest text-blue-700 uppercase">
              Portal institucional
            </span>

            <h2 className="mt-2 text-3xl sm:text-4xl font-bold text-slate-900 tracking-tight">
              Iniciar sesión
            </h2>

            <p className="mt-3 text-sm sm:text-base text-slate-500">
              Acceda con sus credenciales institucionales.
            </p>

          </div>

          {(errorMsg || errorSesion) && (
            <div
              role="alert"
              className="mb-5 p-4 rounded-xl bg-red-50 border border-red-200 text-red-700 text-sm"
            >
              {errorMsg || errorSesion}
            </div>
          )}

          {/* Formulario */}
          <form
            onSubmit={handleSubmit}
            className="space-y-6"
          >

            <div>

              <label
                htmlFor="correo"
                className="block text-sm font-semibold text-slate-700 mb-2"
              >
                Correo electrónico
              </label>

              <div className="relative">

                <svg
                  className="absolute left-4 top-1/2 -translate-y-1/2 w-5 h-5 text-slate-400"
                  viewBox="0 0 24 24"
                  fill="none"
                  stroke="currentColor"
                  strokeWidth="1.7"
                  aria-hidden="true"
                >
                  <rect x="3" y="5" width="18" height="14" rx="2" />
                  <path d="m3 7 9 6 9-6" />
                </svg>

                <input
                  id="correo"
                  type="email"
                  name="correo"
                  autoComplete="username"
                  placeholder="Ingrese su correo electrónico"
                  value={correo}
                  onChange={(e) => setCorreo(e.target.value)}
                  required
                  className="w-full pl-12 pr-4 py-3.5 rounded-xl border border-slate-300 bg-slate-50 text-slate-800 placeholder-slate-400 focus:bg-white focus:outline-none focus:ring-2 focus:ring-blue-500 transition-all"
                />

              </div>
            </div>

            <div>

              <label
                htmlFor="password"
                className="block text-sm font-semibold text-slate-700 mb-2"
              >
                Contraseña
              </label>

              <div className="relative">

                <svg
                  className="absolute left-4 top-1/2 -translate-y-1/2 w-5 h-5 text-slate-400"
                  viewBox="0 0 24 24"
                  fill="none"
                  stroke="currentColor"
                  strokeWidth="1.7"
                  aria-hidden="true"
                >
                  <rect x="4" y="10" width="16" height="11" rx="2" />
                  <path d="M8 10V6a4 4 0 0 1 8 0v4" />
                </svg>

                <input
                  id="password"
                  type={mostrarPassword ? "text" : "password"}
                  name="password"
                  autoComplete="current-password"
                  placeholder="Ingrese su contraseña"
                  value={password}
                  onChange={(e) => setPassword(e.target.value)}
                  required
                  className="w-full pl-12 pr-12 py-3.5 rounded-xl border border-slate-300 bg-slate-50 text-slate-800 placeholder-slate-400 focus:bg-white focus:outline-none focus:ring-2 focus:ring-blue-500 transition-all"
                />

                <button
                  type="button"
                  onClick={() =>
                    setMostrarPassword(!mostrarPassword)
                  }
                  aria-label={
                    mostrarPassword
                      ? "Ocultar contraseña"
                      : "Mostrar contraseña"
                  }
                  aria-pressed={mostrarPassword}
                  className="absolute right-4 top-1/2 -translate-y-1/2 text-slate-400 hover:text-blue-700"
                >

                  <svg
                    viewBox="0 0 24 24"
                    fill="none"
                    stroke="currentColor"
                    strokeWidth="1.7"
                    className="w-5 h-5"
                    aria-hidden="true"
                  >
                    <path d="M2 12s3.6-7 10-7 10 7 10 7-3.6 7-10 7-10-7-10-7z" />
                    <circle cx="12" cy="12" r="3" />

                    {mostrarPassword && (
                      <path d="M3 3l18 18" />
                    )}
                  </svg>

                </button>

              </div>
            </div>

            <button
              type="submit"
              disabled={cargando}
              className="w-full flex items-center justify-center gap-3 py-3.5 px-4 rounded-xl bg-blue-900 text-white font-semibold shadow-lg hover:bg-blue-800 active:scale-95 focus-visible:ring-2 focus-visible:ring-blue-500 focus-visible:ring-offset-2 transition-all duration-200 disabled:opacity-60 disabled:cursor-not-allowed"
            >

              {cargando ? (
                <>
                  <span className="w-5 h-5 rounded-full border-2 border-white border-t-transparent animate-spin" />

                  Iniciando sesión...
                </>
              ) : (
                <>
                  Ingresar al sistema

                  <svg
                    viewBox="0 0 24 24"
                    fill="none"
                    stroke="currentColor"
                    strokeWidth="2"
                    className="w-5 h-5"
                    aria-hidden="true"
                  >
                    <path d="M5 12h14m-7-7 7 7-7 7" />
                  </svg>
                </>
              )}

            </button>

          </form>

          {/* Soporte institucional */}
          <div className="mt-8 pt-6 border-t border-slate-200 text-center">

            <p className="text-sm text-slate-500">
              ¿Tiene problemas para ingresar?
            </p>

            <p className="mt-1 text-sm font-medium text-blue-800">
              Contacte al administrador institucional.
            </p>

          </div>

          <p className="mt-6 text-xs text-center text-slate-500">
            Uso exclusivo para servidores y usuarios autorizados.
          </p>

        </section>

      </main>

      {/* Pie de página */}
      <footer className="relative z-10 mt-8 text-center text-xs sm:text-sm text-slate-500">

        <p className="font-medium">
          © {new Date().getFullYear()} SIPEIP
        </p>

        <p className="mt-1">
          Secretaría Nacional de Planificación · Ecuador
        </p>

      </footer>

    </div>
  );
};

export default Login;