import { useEffect, useState, useCallback } from "react";
import { Link } from "react-router-dom";
import toast from "react-hot-toast";
import { http, unwrap } from "../api/client";
import Spinner from "../components/Spinner";
import EmptyState from "../components/EmptyState";

export default function AdminUsersPage() {
  const [list, setList] = useState([]);
  const [err, setErr] = useState(null);
  const [loading, setLoading] = useState(true);
  const [busy, setBusy] = useState(null);

  const load = useCallback(async () => {
    setErr(null);
    setLoading(true);
    try {
      const l = await unwrap(http.get("/api/admin/users?size=200"));
      setList(l || []);
    } catch (e) {
      setErr(e.message);
      toast.error(e.message);
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    load();
  }, [load]);

  const block = async (id, blockUser) => {
    setBusy(String(id));
    setErr(null);
    try {
      if (blockUser) {
        await unwrap(http.put(`/api/admin/users/${id}/block`));
        toast.success("Пользователь заблокирован");
      } else {
        await unwrap(http.put(`/api/admin/users/${id}/unblock`));
        toast.success("Разблокирован");
      }
      await load();
    } catch (e) {
      const msg = e.response?.data?.error?.message || e.message;
      setErr(msg);
      toast.error(msg);
    } finally {
      setBusy(null);
    }
  };

  if (loading) {
    return (
      <div className="page">
        <Spinner label="Пользователи…" />
      </div>
    );
  }
  if (err && !list.length) {
    return (
      <div className="page">
        <EmptyState
          title="Ошибка"
          hint={err}
          action={
            <button type="button" className="btn btn-primary" onClick={load}>
              Повторить
            </button>
          }
        />
      </div>
    );
  }

  return (
    <div className="page admin-page">
      <header className="page-head">
        <h1>Пользователи</h1>
        <p className="muted">Список учётных записей (admin)</p>
        <p>
          <Link to="/admin/moderation" className="muted small">
            Модерация →
          </Link>
        </p>
      </header>
      <ul className="admin-user-list">
        {list.map((u) => (
          <li key={u.id} className="card-elevated admin-user-row">
            <div>
              <strong>{u.email}</strong>
              <span className="admin-badges">
                <span className="chip chip--light">{u.role}</span>
                <span
                  className={`chip ${
                    u.status === "BLOCKED" ? "chip--danger" : u.status === "ACTIVE" ? "chip--ok" : ""
                  }`}
                >
                  {u.status}
                </span>
              </span>
            </div>
            <div className="admin-user-actions">
              {u.status === "ACTIVE" ? (
                <button
                  type="button"
                  className="btn btn-ghost"
                  onClick={() => block(u.id, true)}
                  disabled={busy === String(u.id)}
                >
                  {busy === String(u.id) ? "…" : "Блок"}
                </button>
              ) : u.status === "BLOCKED" ? (
                <button
                  type="button"
                  className="btn btn-primary"
                  onClick={() => block(u.id, false)}
                  disabled={busy === String(u.id)}
                >
                  {busy === String(u.id) ? "…" : "Разблок"}
                </button>
              ) : null}
            </div>
          </li>
        ))}
      </ul>
    </div>
  );
}
