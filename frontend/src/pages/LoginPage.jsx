import { useState, useEffect } from "react";
import { Link, useNavigate, useLocation } from "react-router-dom";
import toast from "react-hot-toast";
import { useAuth } from "../auth/AuthContext";

export default function LoginPage() {
  const { login, access } = useAuth();
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [loading, setLoading] = useState(false);
  const nav = useNavigate();
  const loc = useLocation();
  const fromPath = loc.state?.from?.pathname;
  const from =
    fromPath && !["/login", "/register", "/forgot-password"].includes(fromPath)
      ? fromPath
      : "/feed";

  useEffect(() => {
    if (access) {
      nav(from, { replace: true });
    }
  }, [access, nav, from]);

  const submit = async (e) => {
    e.preventDefault();
    setLoading(true);
    try {
      await login(email, password);
      toast.success("С возвращением!");
      nav(from, { replace: true });
    } catch (x) {
      toast.error(x.message || "Не удалось войти");
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="auth-page">
      <div className="auth-card card-elevated">
        <h1 className="auth-title">Вход</h1>
        <p className="auth-sub">Добро пожаловать в Finder</p>
        <form className="form-stack" onSubmit={submit}>
          <label className="field">
            <span>Email</span>
            <input
              type="email"
              value={email}
              onChange={(e) => setEmail(e.target.value)}
              placeholder="you@example.com"
              autoComplete="email"
              required
            />
          </label>
          <label className="field">
            <span>Пароль</span>
            <input
              type="password"
              value={password}
              onChange={(e) => setPassword(e.target.value)}
              placeholder="••••••••"
              autoComplete="current-password"
              required
            />
          </label>
          <button type="submit" className="btn btn-primary btn-block" disabled={loading}>
            {loading ? "Входим…" : "Войти"}
          </button>
        </form>
        <p className="auth-footer">
          <Link to="/forgot-password">Забыли пароль?</Link>
        </p>
        <p className="auth-footer muted">
          Нет аккаунта? <Link to="/register">Регистрация</Link>
        </p>
      </div>
    </div>
  );
}
