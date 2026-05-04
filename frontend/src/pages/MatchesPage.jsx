import { useEffect, useState, useMemo } from "react";
import { Link } from "react-router-dom";
import toast from "react-hot-toast";
import { http, unwrap } from "../api/client";
import Spinner from "../components/Spinner";
import EmptyState from "../components/EmptyState";

function formatAt(iso) {
  if (!iso) return "";
  try {
    return new Date(iso).toLocaleDateString("ru-RU", {
      day: "numeric",
      month: "long",
      year: "numeric",
    });
  } catch {
    return "";
  }
}

export default function MatchesPage() {
  const [matches, setMatches] = useState([]);
  const [chats, setChats] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    (async () => {
      try {
        const [m, c] = await Promise.all([
          unwrap(http.get("/api/matches")),
          unwrap(http.get("/api/chats")),
        ]);
        setMatches(m || []);
        setChats(c || []);
      } catch (e) {
        toast.error(e.message);
      } finally {
        setLoading(false);
      }
    })();
  }, []);

  const chatByOther = useMemo(() => {
    const map = new Map();
    (chats || []).forEach((x) => {
      if (x.otherUserId) {
        map.set(String(x.otherUserId), x);
      }
    });
    return map;
  }, [chats]);

  if (loading) {
    return (
      <div className="page">
        <Spinner label="Матчи…" />
      </div>
    );
  }

  if (!matches.length) {
    return (
      <div className="page">
        <EmptyState
          title="Пока нет матчей"
          hint="Поставьте лайк в лентe — при взаимности появится матч."
          action={
            <Link to="/feed" className="btn btn-primary">
              В ленту
            </Link>
          }
        />
      </div>
    );
  }

  return (
    <div className="page">
      <header className="page-head">
        <h1>Матчи</h1>
        <p className="muted">Взаимные лайки</p>
      </header>
      <div className="match-grid">
        {matches.map((m) => {
          const ch = m.otherUserId != null ? chatByOther.get(String(m.otherUserId)) : null;
          return (
            <div key={m.matchId} className="card-elevated match-card">
              <div className="match-card__avatar" aria-hidden>
                ♥
              </div>
              <h3>Матч</h3>
              <p className="muted small">С {formatAt(m.createdAt)}</p>
              <p className="match-card__id">ID: {String(m.otherUserId).slice(0, 8)}…</p>
              {ch ? (
                <Link to={`/chats/${ch.id}`} className="btn btn-primary btn-block">
                  Написать
                </Link>
              ) : (
                <p className="msg small">Чат скоро появится (синхронизация) или откройте «Сообщения».</p>
              )}
            </div>
          );
        })}
      </div>
    </div>
  );
}
