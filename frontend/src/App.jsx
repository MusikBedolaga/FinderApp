import { Routes, Route, Navigate, useLocation } from "react-router-dom";
import { useAuth } from "./auth/AuthContext";
import AppShell from "./components/AppShell";
import LoginPage from "./pages/LoginPage";
import RegisterPage from "./pages/RegisterPage";
import ForgotPasswordPage from "./pages/ForgotPasswordPage";
import FeedPage from "./pages/FeedPage";
import ProfilePage from "./pages/ProfilePage";
import EditProfilePage from "./pages/EditProfilePage";
import ChatsPage from "./pages/ChatsPage";
import ChatPage from "./pages/ChatPage";
import MatchesPage from "./pages/MatchesPage";
import AdminUsersPage from "./pages/AdminUsersPage";
import AdminModerationPage from "./pages/AdminModerationPage";
import LandingPage from "./pages/LandingPage";

function Private({ children, adminOnly }) {
  const { access, role } = useAuth();
  const loc = useLocation();
  if (!access) {
    return <Navigate to="/login" state={{ from: loc }} replace />;
  }
  if (adminOnly && role !== "ADMIN") {
    return <Navigate to="/feed" replace />;
  }
  return children;
}

function HomeRoute() {
  const { access } = useAuth();
  if (access) {
    return <Navigate to="/feed" replace />;
  }
  return <LandingPage />;
}

export default function App() {
  return (
    <AppShell>
      <Routes>
        <Route path="/" element={<HomeRoute />} />
        <Route path="/login" element={<LoginPage />} />
        <Route path="/register" element={<RegisterPage />} />
        <Route path="/forgot-password" element={<ForgotPasswordPage />} />
        <Route
          path="/feed"
          element={
            <Private>
              <FeedPage />
            </Private>
          }
        />
        <Route
          path="/profile"
          element={
            <Private>
              <ProfilePage />
            </Private>
          }
        />
        <Route
          path="/profile/edit"
          element={
            <Private>
              <EditProfilePage />
            </Private>
          }
        />
        <Route
          path="/chats"
          element={
            <Private>
              <ChatsPage />
            </Private>
          }
        />
        <Route
          path="/chats/:id"
          element={
            <Private>
              <ChatPage />
            </Private>
          }
        />
        <Route
          path="/matches"
          element={
            <Private>
              <MatchesPage />
            </Private>
          }
        />
        <Route
          path="/admin/users"
          element={
            <Private adminOnly>
              <AdminUsersPage />
            </Private>
          }
        />
        <Route
          path="/admin/moderation"
          element={
            <Private adminOnly>
              <AdminModerationPage />
            </Private>
          }
        />
        <Route path="*" element={<p className="page">Страница не найдена</p>} />
      </Routes>
    </AppShell>
  );
}
