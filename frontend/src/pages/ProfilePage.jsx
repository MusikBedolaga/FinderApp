import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import toast from "react-hot-toast";
import { http, unwrap } from "../api/client";
import Spinner from "../components/Spinner";

export default function ProfilePage() {
  const [p, setP] = useState(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    (async () => {
      try {
        const d = await unwrap(http.get("/api/profiles/me"));
        setP(d);
      } catch (e) {
        toast.error(e.message);
      } finally {
        setLoading(false);
      }
    })();
  }, []);

  if (loading) {
    return (
      <div className="page">
        <Spinner label="Профиль…" />
      </div>
    );
  }
  if (!p) {
    return <p className="error">Профиль недоступен</p>;
  }
  const cover = p.photos && p.photos.length > 0 ? p.photos[0].url : null;
  return (
    <div className="page profile-view">
      <div className="profile-hero">
        {cover ? (
          <img src={cover} alt="" className="profile-hero__img" />
        ) : (
          <div className="profile-hero__placeholder">{(p.displayName || p.firstName || "?").slice(0, 1)}</div>
        )}
        <div className="profile-hero__overlay">
          <h1>{p.displayName || `${p.firstName || ""} ${p.lastName || ""}`.trim() || "Профиль"}</h1>
          <p className="muted">
            {p.city || "—"} · {p.age != null ? `${p.age} лет` : "возраст не указан"}
          </p>
        </div>
      </div>
      <div className="card-elevated profile-body">
        <p>{p.bio || "Добавьте пару слов о себе в настройках."}</p>
        {p.interests && p.interests.length > 0 && (
          <div className="swipe-chips" style={{ marginTop: 12 }}>
            {p.interests.map((t) => (
              <span key={t} className="chip">
                {t}
              </span>
            ))}
          </div>
        )}
        <div className="profile-actions" style={{ marginTop: 20, display: "flex", flexDirection: "column", gap: 10 }}>
          <Link to="/profile/edit" className="btn btn-primary btn-block">
            Редактировать профиль
          </Link>
          <div style={{ display: "flex", gap: 8 }}>
            <Link to="/matches" className="btn btn-ghost" style={{ flex: 1, textAlign: "center" }}>
              Матчи
            </Link>
            <Link to="/chats" className="btn btn-ghost" style={{ flex: 1, textAlign: "center" }}>
              Чаты
            </Link>
          </div>
        </div>
      </div>
    </div>
  );
}
