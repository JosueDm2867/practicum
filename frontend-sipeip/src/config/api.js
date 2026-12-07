import axios from "axios";

export const API_URL = (process.env.REACT_APP_API_URL || "http://localhost:8080/api").replace(/\/+$/, "");
const api = axios.create({ baseURL: API_URL, timeout: 35000 });

function esApiPropia(config) {
  const base = new URL(API_URL, window.location.origin);

  const url = new URL(
    api.getUri(config),
    window.location.origin
  );

  return (
    url.origin === base.origin &&
    url.pathname.startsWith(
      base.pathname.replace(/\/+$/, "") + "/"
    )
  );
}
export function instalarInterceptors(cliente, sesionExpirada) {
  const request = cliente.interceptors.request.use(config => {
    if (!esApiPropia(config)) return config;
    const url = new URL(axios.getUri(config), window.location.origin);
    if (url.pathname.endsWith("/auth/login")) return config;
    const token = localStorage.getItem("token");
    if (token) config.headers.Authorization = `Bearer ${token}`;
    return config;
  });
  const response = cliente.interceptors.response.use(
    res => res,
    error => {
      const config = error.config;
      if (error.response?.status === 401 && config && esApiPropia(config)) {
        const enviado = config.headers?.Authorization;
        const actual = localStorage.getItem("token");
        if (actual && enviado === `Bearer ${actual}`) sesionExpirada();
      }
      return Promise.reject(error);
    }
  );
  return () => {
    cliente.interceptors.request.eject(request);
    cliente.interceptors.response.eject(response);
  };
}
export default api;
