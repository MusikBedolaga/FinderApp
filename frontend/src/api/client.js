import axios from "axios";

/** Только API Gateway: см. VITE_API_BASE; в dev — http://localhost:8080 */
const base = import.meta.env.VITE_API_BASE ?? "";

export const http = axios.create({
  baseURL: base,
  headers: { "Content-Type": "application/json" },
});

function onUnauthorized() {
  try {
    localStorage.removeItem("finder_access");
    localStorage.removeItem("finder_refresh");
  } catch {
    // ignore
  }
  if (!window.location.pathname.startsWith("/login")) {
    window.location.assign("/login");
  }
}

http.interceptors.request.use((config) => {
  const t = localStorage.getItem("finder_access");
  if (t) {
    config.headers.Authorization = `Bearer ${t}`;
  }
  return config;
});

http.interceptors.response.use(
  (r) => r,
  (err) => {
    const url = err.config?.url || "";
    const isAuthAnon = ["/api/auth/login", "/api/auth/register", "/api/auth/refresh", "/api/auth/me"].some((p) =>
      url.includes(p)
    );
    if (err.response?.status === 401 && !isAuthAnon) {
      onUnauthorized();
    }
    const d = err.response && err.response.data;
    if (d && d.error) {
      const e = new Error(d.error.message || "Ошибка");
      e.code = d.error.code;
      e.status = err.response?.status;
      return Promise.reject(e);
    }
    if (d && d.message) {
      const e = new Error(d.message);
      e.status = err.response?.status;
      return Promise.reject(e);
    }
    return Promise.reject(err);
  }
);

export async function unwrap(promise) {
  const { data } = await promise;
  if (!data || data.success !== true) {
    const m = (data && data.error && data.error.message) || "Ошибка";
    const err = new Error(m);
    err.code = data && data.error && data.error.code;
    throw err;
  }
  return data.data;
}
