import { useEffect, useState, useCallback } from "react";
import { Link } from "react-router-dom";
import toast from "react-hot-toast";
import { http, unwrap } from "../api/client";
import Spinner from "../components/Spinner";
import EmptyState from "../components/EmptyState";

function formatT(iso) {
  if (!iso) return "—";
  try {
    return new Date(iso).toLocaleString("ru-RU");
  } catch {
    return "—";
  }
}

function scorePct(s) {
  if (s == null || Number.isNaN(s)) return "—";
  return s <= 1 ? `${Math.round(s * 100)}%` : String(s);
}

export default function AdminModerationPage() {
  const [blocked, setBlocked] = useState([]);
  const [complaints, setComplaints] = useState([]);
  const [loading, setLoading] = useState(true);

  const load = useCallback(async () => {
    setLoading(true);
    try {
      const b = await unwrap(http.get("/api/admin/moderation/blocked-messages"));
      setBlocked(b || []);
    } catch (e) {
      toast.error(e.message);
      setBlocked([]);
    }
    try {
      const c = await unwrap(http.get("/api/admin/moderation/complaints"));
      setComplaints(c || []);
    } catch {
      setComplaints([]);
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    load();
  }, [load]);

  if (loading) {
    return (
      <div className="page">
        <Spinner label="Модерация…" />
      </div>
    );
  }

  return (
    <div className="page admin-page">
      <header className="page-head">
        <h1>Модерация</h1>
        <p className="muted">ML-блоки и жалобы (MVP)</p>
        <p>
          <Link to="/admin/users" className="muted small">
            ← Пользователи
          </Link>{" "}
          <button type="button" className="btn btn-ghost" onClick={load}>
            Обновить
          </button>
        </p>
      </header>

      <section className="mod-section">
        <h2>Заблокированные сообщения (ML)</h2>
        {blocked.length === 0 ? (
          <EmptyState title="Пока пусто" hint="События токсичности попадают сюда из логов." />
        ) : (
          <ul className="mod-list">
            {blocked.map((row) => (
              <li key={row.id} className="card-elevated mod-item">
                <div className="mod-item__head">
                  <span className="chip">toxic {scorePct(row.score)}</span>
                  <time className="muted small">{formatT(row.createdAt)}</time>
                </div>
                <p className="mod-item__preview">{row.preview || "—"}</p>
                <p className="msg small">chat: {row.chatId} · sender: {row.senderId}</p>
              </li>
            ))}
          </ul>
        )}
      </section>

      <section className="mod-section" style={{ marginTop: 32 }}>
        <h2>Жалобы (MVP)</h2>
        {complaints.length === 0 ? (
          <EmptyState title="Жалоб нет" hint="Таблица admin_complaints_mvp в БД." />
        ) : (
          <ul className="mod-list">
            {complaints.map((q) => (
              <li key={q.id} className="card-elevated mod-item">
                <p>
                  <strong>{q.status}</strong> · {q.reason || "—"}
                </p>
                <p className="msg small">{q.details}</p>
                <p className="msg small">
                  {q.reporterId} → {q.targetUserId} · {formatT(q.createdAt)}
                </p>
              </li>
            ))}
          </ul>
        )}
      </section>
    </div>
  );
}
