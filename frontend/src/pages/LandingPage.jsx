import { Link } from "react-router-dom";

export default function LandingPage() {
  return (
    <div className="landing">
      <div className="landing__hero">
        <h1 className="landing__title">Finder</h1>
        <p className="landing__sub">Знакомства без лишнего. Свайпай, матчься, пиши.</p>
        <div className="landing__cta">
          <Link to="/register" className="btn btn-primary btn-lg">
            Создать аккаунт
          </Link>
          <Link to="/login" className="btn btn-ghost btn-lg">
            Войти
          </Link>
        </div>
      </div>
    </div>
  );
}
