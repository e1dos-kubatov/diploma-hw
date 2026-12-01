import { FormEvent, useEffect, useState } from "react";
import { api, isManager, Room, RoomStatus, User } from "../api";

const STATUSES: RoomStatus[] = ["CLEAN", "DIRTY", "CLEANING_IN_PROGRESS", "INSPECTED", "OUT_OF_ORDER"];

export default function RoomsPage({ me }: { me: User }) {
  const canCreate = me.role === "OWNER" || me.role === "ADMIN";
  const canChange = isManager(me.role) || me.role === "HOUSEKEEPER";
  const [rooms, setRooms] = useState<Room[]>([]);
  const [number, setNumber] = useState("");
  const [floor, setFloor] = useState("");
  const [error, setError] = useState("");

  const load = () => api.rooms().then(setRooms).catch((e) => setError(e.message));
  useEffect(() => { load(); }, []);

  async function create(e: FormEvent) {
    e.preventDefault();
    setError("");
    try { await api.createRoom(number, floor ? Number(floor) : undefined); setNumber(""); setFloor(""); load(); }
    catch (err) { setError((err as Error).message); }
  }

  async function change(id: number, s: RoomStatus) {
    setError("");
    try { await api.setRoomStatus(id, s); load(); } catch (err) { setError((err as Error).message); }
  }

  return (
    <>
      <h2>Номера</h2>
      {error && <p className="error">{error}</p>}
      {canCreate && (
        <form className="card row" onSubmit={create}>
          <input placeholder="Номер комнаты" value={number} onChange={(e) => setNumber(e.target.value)} required />
          <input type="number" placeholder="Этаж" value={floor} onChange={(e) => setFloor(e.target.value)} />
          <button className="primary" type="submit">Добавить</button>
        </form>
      )}
      <div className="grid">
        {rooms.map((r) => (
          <div className={`card room ${r.status}`} key={r.id}>
            <strong>{r.number}</strong>
            <small>Этаж: {r.floor ?? "—"}</small>
            <select disabled={!canChange} value={r.status} onChange={(e) => change(r.id, e.target.value as RoomStatus)}>
              {STATUSES.map((s) => <option key={s}>{s}</option>)}
            </select>
          </div>
        ))}
        {rooms.length === 0 && <p>Номеров пока нет</p>}
      </div>
    </>
  );
}
