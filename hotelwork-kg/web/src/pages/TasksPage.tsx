import { FormEvent, useCallback, useEffect, useState } from "react";
import { api, isManager, Room, Task, TaskPriority, TaskStatus, TaskType, User } from "../api";

const STATUSES: TaskStatus[] = ["NEW", "IN_PROGRESS", "DONE", "CANCELLED"];

export default function TasksPage({ me }: { me: User }) {
  const manager = isManager(me.role);
  const [tasks, setTasks] = useState<Task[]>([]);
  const [filter, setFilter] = useState<TaskStatus | "">("");
  const [users, setUsers] = useState<User[]>([]);
  const [rooms, setRooms] = useState<Room[]>([]);
  const [error, setError] = useState("");
  const [form, setForm] = useState({ title: "", description: "", type: "GENERAL" as TaskType,
    priority: "NORMAL" as TaskPriority, assigneeId: "", roomId: "", dueAt: "" });

  const load = useCallback(() => {
    api.tasks(filter || undefined).then(setTasks).catch((e) => setError(e.message));
  }, [filter]);

  useEffect(load, [load]);
  useEffect(() => {
    api.rooms().then(setRooms);
    if (manager) api.users().then(setUsers);
  }, [manager]);

  async function create(e: FormEvent) {
    e.preventDefault();
    setError("");
    try {
      await api.createTask({
        title: form.title, description: form.description || null, type: form.type, priority: form.priority,
        assigneeId: form.assigneeId ? Number(form.assigneeId) : null,
        roomId: form.roomId ? Number(form.roomId) : null,
        dueAt: form.dueAt ? new Date(form.dueAt).toISOString() : null,
      });
      setForm({ ...form, title: "", description: "" });
      load();
    } catch (err) { setError((err as Error).message); }
  }

  async function change(id: number, s: TaskStatus) {
    setError("");
    try { await api.setTaskStatus(id, s); load(); } catch (err) { setError((err as Error).message); }
  }

  const userName = (id: number | null) => users.find((u) => u.id === id)?.fullName ?? (id === me.id ? me.fullName : id ?? "—");
  const roomNo = (id: number | null) => rooms.find((r) => r.id === id)?.number ?? "—";

  return (
    <>
      <h2>Задачи</h2>
      {error && <p className="error">{error}</p>}
      {manager && (
        <form className="card row" onSubmit={create}>
          <input placeholder="Название" value={form.title} onChange={(e) => setForm({ ...form, title: e.target.value })} required />
          <input placeholder="Описание" value={form.description} onChange={(e) => setForm({ ...form, description: e.target.value })} />
          <select value={form.type} onChange={(e) => setForm({ ...form, type: e.target.value as TaskType })}>
            <option>GENERAL</option><option>CLEANING</option><option>MAINTENANCE</option>
          </select>
          <select value={form.priority} onChange={(e) => setForm({ ...form, priority: e.target.value as TaskPriority })}>
            <option>LOW</option><option>NORMAL</option><option>HIGH</option><option>URGENT</option>
          </select>
          <select value={form.assigneeId} onChange={(e) => setForm({ ...form, assigneeId: e.target.value })}>
            <option value="">Исполнитель…</option>
            {users.map((u) => <option key={u.id} value={u.id}>{u.fullName}</option>)}
          </select>
          <select value={form.roomId} onChange={(e) => setForm({ ...form, roomId: e.target.value })}>
            <option value="">Номер…</option>
            {rooms.map((r) => <option key={r.id} value={r.id}>{r.number}</option>)}
          </select>
          <input type="datetime-local" value={form.dueAt} onChange={(e) => setForm({ ...form, dueAt: e.target.value })} />
          <button className="primary" type="submit">Создать</button>
        </form>
      )}
      <label>Фильтр:{" "}
        <select value={filter} onChange={(e) => setFilter(e.target.value as TaskStatus | "")}>
          <option value="">Все</option>
          {STATUSES.map((s) => <option key={s}>{s}</option>)}
        </select>
      </label>
      <table>
        <thead><tr><th>Задача</th><th>Тип</th><th>Приоритет</th><th>Исполнитель</th><th>Номер</th><th>Срок</th><th>Статус</th></tr></thead>
        <tbody>
          {tasks.map((t) => (
            <tr key={t.id}>
              <td><strong>{t.title}</strong><br /><small>{t.description}</small></td>
              <td>{t.type}</td><td>{t.priority}</td>
              <td>{userName(t.assigneeId)}</td><td>{roomNo(t.roomId)}</td>
              <td>{t.dueAt ? new Date(t.dueAt).toLocaleString() : "—"}</td>
              <td>
                <select value={t.status} onChange={(e) => change(t.id, e.target.value as TaskStatus)}>
                  {STATUSES.map((s) => <option key={s}>{s}</option>)}
                </select>
              </td>
            </tr>
          ))}
          {tasks.length === 0 && <tr><td colSpan={7}>Задач нет</td></tr>}
        </tbody>
      </table>
    </>
  );
}
