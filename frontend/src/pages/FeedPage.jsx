import { useEffect, useState, useCallback } from "react";
import toast from "react-hot-toast";
import { http, unwrap } from "../api/client";
import Spinner from "../components/Spinner";
import EmptyState from "../components/EmptyState";

function CandidateCard({ c }) {
  const photo = c.photos && c.photos.length > 0 ? c.photos[0].url : null;
  return (
    <div className="swipe-card">
      <div className="swipe-card__media">
        {photo ? (
          <img src={photo} alt="" className="swipe-card__img" />
        ) : (
          <div className="swipe-card__placeholder" aria-hidden>
            <span>{(c.displayName || "?").slice(0, 1)}</span>
          </div>
        )}
        <div className="swipe-card__gradient" />
        <div className="swipe-card__content">
          <h2 className="swipe-card__name">{c.displayName || "Анкета"}</h2>
          <p className="swipe-card__meta">
            {c.city || "Город не указан"} · {c.age != null ? `${c.age} лет` : "возраст ?"}
          </p>
          {c.bio && <p className="swipe-card__bio">{c.bio}</p>}
          {c.interests && c.interests.length > 0 && (
            <div className="swipe-chips">
              {c.interests.slice(0, 6).map((t) => (
                <span key={t} className="chip">
                  {t}
                </span>
              ))}
            </div>
          )}
        </div>
      </div>
    </div>
  );
}

export default function FeedPage() {
  const [candidates, setCandidates] = useState([]);
  const [idx, setIdx] = useState(0);
  const [loading, setLoading] = useState(true);
  const [err, setErr] = useState(null);
  const [actionLoading, setActionLoading] = useState(false);

  const load = useCallback(async () => {
    setErr(null);
    setLoading(true);
    try {
      const l = await unwrap(http.get("/api/matches/candidates?limit=20"));
      setCandidates(l || []);
      setIdx(0);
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

  const swipe = async (like) => {
    if (!candidates.length) return;
    const u = candidates[idx];
    setActionLoading(true);
    try {
      await unwrap(
        http.post("/api/matches/swipes", {
          targetUserId: u.userId,
          type: like ? "LIKE" : "DISLIKE",
        })
      );
      if (like) {
        toast.success("Лайк отправлён", { duration: 2000 });
      }
      if (idx + 1 < candidates.length) {
        setIdx(idx + 1);
      } else {
        setCandidates([]);
        setIdx(0);
      }
    } catch (e) {
      toast.error(e.message);
    } finally {
      setActionLoading(false);
    }
  };

  if (loading) {
    return (
      <div className="page">
        <Spinner label="Ищем анкеты…" />
      </div>
    );
  }
  if (err && !candidates.length) {
    return (
      <div className="page">
        <EmptyState
          title="Не удалось загрузить ленту"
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
  if (!candidates.length) {
    return (
      <div className="page">
        <EmptyState
          title="Пока никого нет"
          hint="Попробуйте позже или обновите — подберём новых людей."
          action={
            <button type="button" className="btn btn-primary" onClick={load}>
              Обновить
            </button>
          }
        />
      </div>
    );
  }
  const c = candidates[idx];
  return (
    <div className="page feed-page">
      <header className="page-head">
        <h1>Лента</h1>
        <p className="muted">Свайпай в сторону или кнопками</p>
      </header>
      <div className="swipe-stage">
        <CandidateCard c={c} />
      </div>
      <div className="swipe-actions">
        <button
          type="button"
          className="swipe-btn swipe-btn--pass"
          onClick={() => swipe(false)}
          disabled={actionLoading}
          aria-label="Пропустить"
        >
          ✕
        </button>
        <button
          type="button"
          className="swipe-btn swipe-btn--like"
          onClick={() => swipe(true)}
          disabled={actionLoading}
          aria-label="Лайк"
        >
          ♥
        </button>
      </div>
    </div>
  );
}
