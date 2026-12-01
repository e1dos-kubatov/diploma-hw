import { useEffect, useState } from "react";
import { api, getToken, isManager, setToken, User } from "./api";
import Login from "./pages/Login";
import DashboardPage from "./pages/DashboardPage";
import TasksPage from "./pages/TasksPage";
import RoomsPage from "./pages/RoomsPage";
import StaffPage from "./pages/StaffPage";

type Tab = "dashboard" | "tasks" | "rooms" | "staff";

export default function App() {
  const [user, setUser] = useState<User | null>(null);
  const [loading, setLoading] = useState(!!getToken());
  const [tab, setTab] = useState<Tab>("tasks");

  useEffect(() => {
    if (!getToken()) return;
    api.me().then(setUser).catch(() => setToken(null)).finally(() => setLoading(false));
  }, []);

  const logout = () => { setToken(null); setUser(null); };

  if (loading) return <p className="center">Загрузка…</p>;
  if (!user) return <Login onAuth={(u) => { setUser(u); setTab(isManager(u.role) ? "dashboard" : "tasks"); }} />;

  const manager = isManager(user.role);
  const tabs: [Tab, string][] = [
    ...(manager ? ([["dashboard", "Панель"]] as [Tab, string][]) : []),
    ["tasks", "Задачи"],
    ["rooms", "Номера"],
    ...(manager ? ([["staff", "Персонал"]] as [Tab, string][]) : []),
  ];

  return (
    <div className="layout">
      <header>
        <strong>HotelWork KG</strong>
        <nav>
          {tabs.map(([k, label]) => (
            <button key={k} className={tab === k ? "active" : ""} onClick={() => setTab(k)}>{label}</button>
          ))}
        </nav>
        <span className="who">{user.fullName} · {user.role}</span>
        <button onClick={logout}>Выйти</button>
      </header>
      <main>
        {tab === "dashboard" && manager && <DashboardPage />}
        {tab === "tasks" && <TasksPage me={user} />}
        {tab === "rooms" && <RoomsPage me={user} />}
        {tab === "staff" && manager && <StaffPage me={user} />}
      </main>
    </div>
  );
}
