import React, { createContext, useContext, useMemo, useState, useCallback, useEffect } from "react";
import { http, unwrap } from "../api/client";

const AuthContext = createContext(null);

function parseJwt(t) {
  if (!t) return null;
  try {
    const p = t.split(".")[1];
    const json = atob(p.replace(/-/g, "+").replace(/_/g, "/"));
    return JSON.parse(json);
  } catch {
    return null;
  }
}

function authHeader(token) {
  return { headers: { Authorization: `Bearer ${token}` } };
}

export function AuthProvider({ children }) {
  const [access, setAccess] = useState(() => localStorage.getItem("finder_access"));
  const [refresh, setRefresh] = useState(() => localStorage.getItem("finder_refresh"));
  const [user, setUser] = useState(null);

  const loadMe = useCallback(async () => {
    if (!access) {
      setUser(null);
      return;
    }
    const data = await unwrap(http.get("/api/auth/me"));
    setUser(data);
  }, [access]);

  useEffect(() => {
    if (access) {
      localStorage.setItem("finder_access", access);
    } else {
      localStorage.removeItem("finder_access");
    }
  }, [access]);

  useEffect(() => {
    if (refresh) {
      localStorage.setItem("finder_refresh", refresh);
    } else {
      localStorage.removeItem("finder_refresh");
    }
  }, [refresh]);

  useEffect(() => {
    loadMe().catch(() => setUser(null));
  }, [loadMe]);

  const login = async (email, password) => {
    const data = await unwrap(
      http.post("/api/auth/login", { email, password })
    );
    localStorage.setItem("finder_access", data.accessToken);
    localStorage.setItem("finder_refresh", data.refreshToken);
    setAccess(data.accessToken);
    setRefresh(data.refreshToken);
    const me = await unwrap(http.get("/api/auth/me", authHeader(data.accessToken)));
    setUser(me);
  };

  const register = async (payload) => {
    const data = await unwrap(
      http.post("/api/auth/register", payload)
    );
    if (import.meta.env.DEV && data.emailVerificationToken) {
      // eslint-disable-next-line no-console
      console.info("[dev] emailVerificationToken", data.emailVerificationToken);
    }
    localStorage.setItem("finder_access", data.accessToken);
    localStorage.setItem("finder_refresh", data.refreshToken);
    setAccess(data.accessToken);
    setRefresh(data.refreshToken);
    const me = await unwrap(http.get("/api/auth/me", authHeader(data.accessToken)));
    setUser(me);
    return data;
  };

  const logout = async () => {
    const rt = localStorage.getItem("finder_refresh");
    try {
      if (rt) {
        await http.post("/api/auth/logout", { refreshToken: rt });
      }
    } catch {
      // игнор: сессия всё равно сбрасывается на клиенте
    }
    setAccess(null);
    setRefresh(null);
    setUser(null);
  };

  const value = useMemo(
    () => ({
      access,
      refresh,
      user,
      role: (user && user.role) || (parseJwt(access) && parseJwt(access).role) || null,
      login,
      register,
      logout,
      loadMe
    }),
    [access, refresh, user, loadMe]
  );

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export function useAuth() {
  return useContext(AuthContext);
}
