import { useEffect, useState } from "react";
import { api, Dashboard } from "../api";

export default function DashboardPage() {
  const [d, setD] = useState<Dashboard | null>(null);
  useEffect(() => { api.dashboard().then(setD); }, []);
  if (!d) return <p>Загрузка…</p>;
  return (
    <>
      <h2>Панель руководителя</h2>
      <div className="grid">
        {Object.entries(d.tasksByStatus).map(([k, v]) => (
          <div className="card stat" key={k}><span>{v}</span><small>Задачи: {k}</small></div>
        ))}
        <div className="card stat warn"><span>{d.overdueTasks}</span><small>Просрочено</small></div>
      </div>
      <h3>Номера по статусам</h3>
      <div className="grid">
        {Object.entries(d.roomsByStatus).map(([k, v]) => (
          <div className="card stat" key={k}><span>{v}</span><small>{k}</small></div>
        ))}
      </div>
    </>
  );
}
