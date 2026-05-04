import { NavLink, Link } from "react-router-dom";
import { useAuth } from "../auth/AuthContext";

export default function AppShell({ children }) {
  const { access, logout, role } = useAuth();
  if (!access) {
    return <main className="app-main app-main--guest">{children}</main>;
  }
  return (
    <div className="app-shell">
      <header className="app-header">
        <Link to="/feed" className="app-logo">
          Finder
        </Link>
        <nav className="app-nav app-nav--desktop" aria-label="Основное">
          <NavLink to="/feed" className={({ isActive }) => (isActive ? "active" : "")}>
            Лента
          </NavLink>
          <NavLink to="/matches">Матчи</NavLink>
          <NavLink to="/chats">Чаты</NavLink>
          <NavLink to="/profile">Профиль</NavLink>
          {role === "ADMIN" && (
            <>
              <NavLink to="/admin/users">Админ</NavLink>
              <NavLink to="/admin/moderation">Модерация</NavLink>
            </>
          )}
        </nav>
        <button type="button" className="btn btn-ghost app-logout" onClick={() => logout()}>
          Выход
        </button>
      </header>
      <main className="app-main">{children}</main>
      <nav className="app-tabbar" aria-label="Нижнее меню">
        <NavLink to="/feed" className={({ isActive }) => `app-tab${isActive ? " active" : ""}`} end>
          <span className="app-tab__icon" aria-hidden>
            ◎
          </span>
          <span>Лента</span>
        </NavLink>
        <NavLink to="/matches" className={({ isActive }) => `app-tab${isActive ? " active" : ""}`}>
          <span className="app-tab__icon" aria-hidden>
            ♥
          </span>
          <span>Матчи</span>
        </NavLink>
        <NavLink to="/chats" className={({ isActive }) => `app-tab${isActive ? " active" : ""}`} end>
          <span className="app-tab__icon" aria-hidden>
            💬
          </span>
          <span>Чаты</span>
        </NavLink>
        <NavLink to="/profile" className={({ isActive }) => `app-tab${isActive ? " active" : ""}`} end>
          <span className="app-tab__icon" aria-hidden>
            ☺
          </span>
          <span>Профиль</span>
        </NavLink>
      </nav>
    </div>
  );
}
