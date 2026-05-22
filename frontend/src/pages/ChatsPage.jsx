import { useCallback, useEffect, useState } from "react";
import { Link } from "react-router-dom";
import toast from "react-hot-toast";
import { http, unwrap } from "../api/client";
import Spinner from "../components/Spinner";
import EmptyState from "../components/EmptyState";

function formatTime(iso) {
  if (!iso) return "";
  try {
    const d = new Date(iso);
    return d.toLocaleString("ru-RU", { day: "numeric", month: "short", hour: "2-digit", minute: "2-digit" });
  } catch {
    return "";
  }
}

export default function ChatsPage() {
  const [list, setList] = useState([]);
  const [loading, setLoading] = useState(true);

  const load = useCallback(async ({ silent = false } = {}) => {
    try {
      const l = await unwrap(http.get("/api/chats"));
      setList(l || []);
    } catch (e) {
      if (!silent) {
        toast.error(e.message);
      }
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    load();
    const timer = window.setInterval(() => load({ silent: true }), 3000);
    const onFocus = () => load({ silent: true });
    window.addEventListener("focus", onFocus);
    document.addEventListener("visibilitychange", onFocus);
    return () => {
      window.clearInterval(timer);
      window.removeEventListener("focus", onFocus);
      document.removeEventListener("visibilitychange", onFocus);
    };
  }, [load]);

  if (loading) {
    return (
      <div className="page">
        <Spinner label="Чаты…" />
      </div>
    );
  }

  return (
    <div className="page">
      <header className="page-head">
        <h1>Сообщения</h1>
        <p className="muted">Диалоги с матчами</p>
      </header>
      {list.length === 0 && (
        <EmptyState
          title="Пока пусто"
          hint="Когда будет взаимный лайк, здесь появится чат."
          action={
            <Link to="/feed" className="btn btn-primary">
              В ленту
            </Link>
          }
        />
      )}
      <ul className="chat-list">
        {list.map((c) => (
          <li key={c.id}>
            <Link to={`/chats/${c.id}`} className="chat-list__item">
              <div className="chat-list__avatar" aria-hidden>
                {(String(c.otherUserId || "").slice(0, 2) || "??").toUpperCase()}
              </div>
              <div className="chat-list__body">
                <div className="chat-list__top">
                  <span className="chat-list__name">Пользователь {String(c.otherUserId).slice(0, 8)}…</span>
                  <time className="chat-list__time">{formatTime(c.lastMessageAt)}</time>
                </div>
                <p className="chat-list__preview">
                  {c.lastMessagePreview != null && c.lastMessagePreview !== ""
                    ? c.lastMessagePreview
                    : "Новый чат — напишите первым"}
                </p>
              </div>
            </Link>
          </li>
        ))}
      </ul>
    </div>
  );
}
