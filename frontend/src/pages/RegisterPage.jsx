import { useState, useEffect } from "react";
import { Link, useNavigate } from "react-router-dom";
import toast from "react-hot-toast";
import { useAuth } from "../auth/AuthContext";

export default function RegisterPage() {
  const { register, access } = useAuth();
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [firstName, setFirstName] = useState("");
  const [lastName, setLastName] = useState("");
  const [age, setAge] = useState(25);
  const [gender, setGender] = useState("MALE");
  const [loading, setLoading] = useState(false);
  const nav = useNavigate();

  useEffect(() => {
    if (access) {
      nav("/feed", { replace: true });
    }
  }, [access, nav]);

  const submit = async (e) => {
    e.preventDefault();
    setLoading(true);
    try {
      await register({
        email,
        password,
        firstName: firstName.trim(),
        lastName: lastName.trim(),
        age: Number(age),
        gender,
      });
      toast.success("Аккаунт создан");
      nav("/feed", { replace: true });
    } catch (x) {
      toast.error(x.message || "Ошибка регистрации");
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="auth-page">
      <div className="auth-card card-elevated">
        <h1 className="auth-title">Регистрация</h1>
        <p className="auth-sub">Создайте профиль за минуту</p>
        <form className="form-stack" onSubmit={submit}>
          <label className="field">
            <span>Email</span>
            <input
              type="email"
              value={email}
              onChange={(e) => setEmail(e.target.value)}
              required
            />
          </label>
          <label className="field">
            <span>Пароль (от 8 символов)</span>
            <input
              type="password"
              value={password}
              onChange={(e) => setPassword(e.target.value)}
              minLength={8}
              required
            />
          </label>
          <div className="form-row">
            <label className="field">
              <span>Имя</span>
              <input value={firstName} onChange={(e) => setFirstName(e.target.value)} required maxLength={100} />
            </label>
            <label className="field">
              <span>Фамилия</span>
              <input value={lastName} onChange={(e) => setLastName(e.target.value)} required maxLength={100} />
            </label>
          </div>
          <label className="field">
            <span>Возраст</span>
            <input type="number" value={age} min={18} max={120} onChange={(e) => setAge(e.target.value)} required />
          </label>
          <label className="field">
            <span>Пол</span>
            <select value={gender} onChange={(e) => setGender(e.target.value)} required>
              <option value="MALE">Мужской</option>
              <option value="FEMALE">Женский</option>
              <option value="OTHER">Другой</option>
              <option value="PREFER_NOT_TO_SAY">Не указывать</option>
            </select>
          </label>
          <button type="submit" className="btn btn-primary btn-block" disabled={loading}>
            {loading ? "Создаём…" : "Создать аккаунт"}
          </button>
        </form>
        <p className="auth-footer muted">
          Уже есть аккаунт? <Link to="/login">Войти</Link>
        </p>
      </div>
    </div>
  );
}
