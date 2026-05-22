import { useCallback, useEffect, useState, useMemo } from "react";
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

  const loadChats = useCallback(async () => {
    const c = await unwrap(http.get("/api/chats"));
    setChats(c || []);
    return c || [];
  }, []);

  useEffect(() => {
    (async () => {
      try {
        const m = await unwrap(http.get("/api/matches"));
        setMatches(m || []);
      } catch (e) {
        toast.error(e.message);
      } finally {
        setLoading(false);
      }
      loadChats().catch(() => {
        toast.error("Матчи загружены, но чаты пока недоступны.");
      });
    })();
  }, [loadChats]);

  const chatByOther = useMemo(() => {
    const map = new Map();
    (chats || []).forEach((x) => {
      if (x.otherUserId) {
        map.set(String(x.otherUserId), x);
      }
    });
    return map;
  }, [chats]);

  const chatByMatch = useMemo(() => {
    const map = new Map();
    (chats || []).forEach((x) => {
      if (x.matchId) {
        map.set(String(x.matchId), x);
      }
    });
    return map;
  }, [chats]);

  useEffect(() => {
    if (!matches.length) return undefined;
    const hasMissingChats = matches.some((m) => {
      const byOther = m.otherUserId != null && chatByOther.has(String(m.otherUserId));
      const byMatch = m.matchId != null && chatByMatch.has(String(m.matchId));
      return !byOther && !byMatch;
    });
    if (!hasMissingChats) return undefined;

    let attempts = 0;
    const timer = window.setInterval(async () => {
      attempts += 1;
      try {
        await loadChats();
      } catch {
        // keep the visible match list stable; the next interval can recover
      }
      if (attempts >= 6) {
        window.clearInterval(timer);
      }
    }, 1000);

    return () => window.clearInterval(timer);
  }, [chatByMatch, chatByOther, loadChats, matches]);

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
          const ch =
            (m.matchId != null ? chatByMatch.get(String(m.matchId)) : null) ||
            (m.otherUserId != null ? chatByOther.get(String(m.otherUserId)) : null);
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
