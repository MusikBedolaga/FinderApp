import { useState } from "react";
import { Link } from "react-router-dom";
import toast from "react-hot-toast";
import { http, unwrap } from "../api/client";

export default function ForgotPasswordPage() {
  const [email, setEmail] = useState("");
  const [token, setToken] = useState("");
  const [newPassword, setNewPassword] = useState("");
  const [mode, setMode] = useState("request");
  const [loading, setLoading] = useState(false);

  const sendForgot = async (e) => {
    e.preventDefault();
    setLoading(true);
    try {
      const res = await unwrap(http.post("/api/auth/forgot-password", { email }));
      toast.success(
        res?.message || "Если email есть в системе, инструкция будет отправлена (MVP)."
      );
      setMode("reset");
    } catch (x) {
      toast.error(x.message || "Ошибка");
    } finally {
      setLoading(false);
    }
  };

  const sendReset = async (e) => {
    e.preventDefault();
    if (newPassword.length < 8) {
      toast.error("Пароль не короче 8 символов");
      return;
    }
    setLoading(true);
    try {
      await unwrap(http.post("/api/auth/reset-password", { token, newPassword }));
      toast.success("Пароль обновлён. Можно войти.");
      setMode("done");
    } catch (x) {
      toast.error(x.message || "Неверный токен или ошибка");
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="auth-page">
      <div className="auth-card card-elevated">
        <h1 className="auth-title">Восстановление доступа</h1>
        {mode === "request" && (
          <form className="form-stack" onSubmit={sendForgot}>
            <p className="muted small">
              Укажите email — в production придёт ссылка. В MVP токен сброса может быть выдан через бэкенд/Redis.
            </p>
            <label className="field">
              <span>Email</span>
              <input type="email" value={email} onChange={(e) => setEmail(e.target.value)} required />
            </label>
            <button type="submit" className="btn btn-primary btn-block" disabled={loading}>
              {loading ? "Отправка…" : "Запросить сброс"}
            </button>
          </form>
        )}
        {mode === "reset" && (
          <form className="form-stack" onSubmit={sendReset}>
            <label className="field">
              <span>Токен сброса</span>
              <input value={token} onChange={(e) => setToken(e.target.value)} placeholder="из письма / админа" required />
            </label>
            <label className="field">
              <span>Новый пароль</span>
              <input
                type="password"
                value={newPassword}
                onChange={(e) => setNewPassword(e.target.value)}
                minLength={8}
                required
              />
            </label>
            <button type="submit" className="btn btn-primary btn-block" disabled={loading}>
              {loading ? "Сохраняем…" : "Установить пароль"}
            </button>
          </form>
        )}
        {mode === "done" && <p className="msg">Готово.</p>}
        <p className="auth-footer">
          <Link to="/login">← Ко входу</Link>
        </p>
      </div>
    </div>
  );
}
