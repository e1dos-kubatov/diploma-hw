import { FormEvent, useState } from "react";
import { api, setToken, User } from "../api";

export default function Login({ onAuth }: { onAuth: (u: User) => void }) {
  const [mode, setMode] = useState<"login" | "register">("login");
  const [f, setF] = useState({ hotelName: "", fullName: "", email: "", password: "" });
  const [error, setError] = useState("");
  const set = (k: keyof typeof f) => (e: React.ChangeEvent<HTMLInputElement>) => setF({ ...f, [k]: e.target.value });

  async function submit(e: FormEvent) {
    e.preventDefault();
    setError("");
    try {
      const res = mode === "login" ? await api.login(f.email, f.password) : await api.registerHotel(f);
      setToken(res.token);
      onAuth(res.user);
    } catch (err) {
      setError((err as Error).message);
    }
  }

  return (
    <form className="card auth" onSubmit={submit}>
      <h1>HotelWork KG</h1>
      <h2>{mode === "login" ? "Вход" : "Регистрация гостиницы"}</h2>
      {mode === "register" && (
        <>
          <input placeholder="Название гостиницы" value={f.hotelName} onChange={set("hotelName")} required />
          <input placeholder="Ваше имя" value={f.fullName} onChange={set("fullName")} required />
        </>
      )}
      <input type="email" placeholder="Email" value={f.email} onChange={set("email")} required />
      <input type="password" placeholder="Пароль (мин. 8 символов)" minLength={8} value={f.password} onChange={set("password")} required />
      {error && <p className="error">{error}</p>}
      <button type="submit" className="primary">{mode === "login" ? "Войти" : "Создать"}</button>
      <button type="button" className="link" onClick={() => setMode(mode === "login" ? "register" : "login")}>
        {mode === "login" ? "Зарегистрировать гостиницу" : "Уже есть аккаунт"}
      </button>
    </form>
  );
}
