import { useEffect, useState } from "react";
import { useNavigate, Link } from "react-router-dom";
import toast from "react-hot-toast";
import { http, unwrap } from "../api/client";
import Spinner from "../components/Spinner";

export default function EditProfilePage() {
  const nav = useNavigate();
  const [d, setD] = useState({
    firstName: "",
    lastName: "",
    bio: "",
    city: "",
    age: "",
  });
  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState(false);

  useEffect(() => {
    (async () => {
      try {
        const p = await unwrap(http.get("/api/profiles/me"));
        setD({
          firstName: p.firstName || "",
          lastName: p.lastName || "",
          bio: p.bio || "",
          city: p.city || "",
          age: p.age != null ? String(p.age) : "",
        });
      } catch (e) {
        toast.error(e.message);
        nav("/profile");
      } finally {
        setLoading(false);
      }
    })();
  }, [nav]);

  const save = async (e) => {
    e.preventDefault();
    setSaving(true);
    try {
      await unwrap(
        http.put("/api/profiles/me", {
          firstName: d.firstName,
          lastName: d.lastName,
          bio: d.bio,
          city: d.city,
          age: d.age ? parseInt(d.age, 10) : null,
        })
      );
      toast.success("Сохранено");
      nav("/profile");
    } catch (x) {
      toast.error(x.message);
    } finally {
      setSaving(false);
    }
  };

  if (loading) {
    return (
      <div className="page">
        <Spinner />
      </div>
    );
  }

  return (
    <div className="page">
      <p>
        <Link to="/profile" className="muted small">
          ← К профилю
        </Link>
      </p>
      <h1>Редактирование</h1>
      <form className="form-stack card-elevated" onSubmit={save}>
        <label className="field">
          <span>Имя</span>
          <input
            value={d.firstName}
            onChange={(e) => setD({ ...d, firstName: e.target.value })}
            maxLength={100}
          />
        </label>
        <label className="field">
          <span>Фамилия</span>
          <input
            value={d.lastName}
            onChange={(e) => setD({ ...d, lastName: e.target.value })}
            maxLength={100}
          />
        </label>
        <label className="field">
          <span>О себе</span>
          <textarea
            rows={4}
            value={d.bio}
            onChange={(e) => setD({ ...d, bio: e.target.value })}
            placeholder="Коротко о вас"
          />
        </label>
        <label className="field">
          <span>Город</span>
          <input value={d.city} onChange={(e) => setD({ ...d, city: e.target.value })} />
        </label>
        <label className="field">
          <span>Возраст</span>
          <input
            value={d.age}
            onChange={(e) => setD({ ...d, age: e.target.value })}
            type="number"
            min="18"
            max="120"
          />
        </label>
        <div className="form-actions">
          <button type="submit" className="btn btn-primary" disabled={saving}>
            {saving ? "Сохранение…" : "Сохранить"}
          </button>
        </div>
      </form>
    </div>
  );
}
