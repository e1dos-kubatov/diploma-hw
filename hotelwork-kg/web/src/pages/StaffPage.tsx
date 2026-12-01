import { FormEvent, useEffect, useState } from "react";
import { api, Department, Role, User } from "../api";

const ROLES: Role[] = ["ADMIN", "HOUSEKEEPING_MANAGER", "HOUSEKEEPER", "TECH_MANAGER", "TECHNICIAN"];

export default function StaffPage({ me }: { me: User }) {
  const canEdit = me.role === "OWNER" || me.role === "ADMIN";
  const [users, setUsers] = useState<User[]>([]);
  const [deps, setDeps] = useState<Department[]>([]);
  const [depName, setDepName] = useState("");
  const [f, setF] = useState({ fullName: "", email: "", password: "", role: "HOUSEKEEPER" as Role, departmentId: "" });
  const [error, setError] = useState("");

  const load = () => {
    api.users().then(setUsers).catch((e) => setError(e.message));
    api.departments().then(setDeps);
  };
  useEffect(load, []);

  async function addUser(e: FormEvent) {
    e.preventDefault();
    setError("");
    try {
      await api.createUser({ fullName: f.fullName, email: f.email, password: f.password, role: f.role,
        departmentId: f.departmentId ? Number(f.departmentId) : undefined });
      setF({ ...f, fullName: "", email: "", password: "" });
      load();
    } catch (err) { setError((err as Error).message); }
  }

  async function addDep(e: FormEvent) {
    e.preventDefault();
    setError("");
    try { await api.createDepartment(depName); setDepName(""); load(); } catch (err) { setError((err as Error).message); }
  }

  return (
    <>
      <h2>Персонал и подразделения</h2>
      {error && <p className="error">{error}</p>}
      {canEdit && (
        <>
          <form className="card row" onSubmit={addDep}>
            <input placeholder="Новое подразделение" value={depName} onChange={(e) => setDepName(e.target.value)} required />
            <button className="primary" type="submit">Добавить подразделение</button>
          </form>
          <form className="card row" onSubmit={addUser}>
            <input placeholder="ФИО" value={f.fullName} onChange={(e) => setF({ ...f, fullName: e.target.value })} required />
            <input type="email" placeholder="Email" value={f.email} onChange={(e) => setF({ ...f, email: e.target.value })} required />
            <input type="password" placeholder="Пароль" minLength={8} value={f.password} onChange={(e) => setF({ ...f, password: e.target.value })} required />
            <select value={f.role} onChange={(e) => setF({ ...f, role: e.target.value as Role })}>
              {ROLES.map((r) => <option key={r}>{r}</option>)}
            </select>
            <select value={f.departmentId} onChange={(e) => setF({ ...f, departmentId: e.target.value })}>
              <option value="">Подразделение…</option>
              {deps.map((d) => <option key={d.id} value={d.id}>{d.name}</option>)}
            </select>
            <button className="primary" type="submit">Добавить сотрудника</button>
          </form>
        </>
      )}
      <table>
        <thead><tr><th>ФИО</th><th>Email</th><th>Роль</th><th>Подразделение</th></tr></thead>
        <tbody>
          {users.map((u) => (
            <tr key={u.id}>
              <td>{u.fullName}</td><td>{u.email}</td><td>{u.role}</td>
              <td>{deps.find((d) => d.id === u.departmentId)?.name ?? "—"}</td>
            </tr>
          ))}
        </tbody>
      </table>
    </>
  );
}
