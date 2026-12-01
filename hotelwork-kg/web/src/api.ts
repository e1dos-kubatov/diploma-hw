export type Role =
  | "SUPER_ADMIN" | "OWNER" | "ADMIN" | "HOUSEKEEPING_MANAGER"
  | "HOUSEKEEPER" | "TECH_MANAGER" | "TECHNICIAN";
export type TaskStatus = "NEW" | "IN_PROGRESS" | "DONE" | "CANCELLED";
export type TaskType = "GENERAL" | "CLEANING" | "MAINTENANCE";
export type TaskPriority = "LOW" | "NORMAL" | "HIGH" | "URGENT";
export type RoomStatus = "CLEAN" | "DIRTY" | "CLEANING_IN_PROGRESS" | "INSPECTED" | "OUT_OF_ORDER";

export interface User { id: number; email: string; fullName: string; role: Role; departmentId: number | null; active: boolean }
export interface Department { id: number; name: string }
export interface Room { id: number; number: string; floor: number | null; status: RoomStatus }
export interface Task {
  id: number; title: string; description: string | null; type: TaskType; priority: TaskPriority;
  status: TaskStatus; assigneeId: number | null; roomId: number | null; dueAt: string | null; createdAt: string;
}
export interface Dashboard {
  tasksByStatus: Record<TaskStatus, number>; overdueTasks: number; roomsByStatus: Record<RoomStatus, number>;
}

export const MANAGER_ROLES: Role[] = ["SUPER_ADMIN", "OWNER", "ADMIN", "HOUSEKEEPING_MANAGER", "TECH_MANAGER"];
export const isManager = (r: Role) => MANAGER_ROLES.includes(r);

const TOKEN_KEY = "hotelwork_token";
export const getToken = () => localStorage.getItem(TOKEN_KEY);
export const setToken = (t: string | null) =>
  t ? localStorage.setItem(TOKEN_KEY, t) : localStorage.removeItem(TOKEN_KEY);

export class ApiError extends Error {
  constructor(public status: number, message: string) { super(message); }
}

async function request<T>(method: string, path: string, body?: unknown): Promise<T> {
  const token = getToken();
  const res = await fetch(`/api${path}`, {
    method,
    headers: {
      "Content-Type": "application/json",
      ...(token ? { Authorization: `Bearer ${token}` } : {}),
    },
    body: body === undefined ? undefined : JSON.stringify(body),
  });
  if (!res.ok) {
    let msg = res.statusText;
    try { msg = (await res.json()).message || (await res.clone().text()) || msg; } catch { /* keep statusText */ }
    throw new ApiError(res.status, msg || `HTTP ${res.status}`);
  }
  return res.status === 204 ? (undefined as T) : res.json();
}

export const api = {
  login: (email: string, password: string) =>
    request<{ token: string; user: User }>("POST", "/auth/login", { email, password }),
  registerHotel: (b: { hotelName: string; fullName: string; email: string; password: string }) =>
    request<{ token: string; user: User }>("POST", "/auth/register-hotel", b),
  me: () => request<User>("GET", "/me"),
  users: () => request<User[]>("GET", "/users"),
  createUser: (b: { email: string; fullName: string; password: string; role: Role; departmentId?: number }) =>
    request<User>("POST", "/users", b),
  departments: () => request<Department[]>("GET", "/departments"),
  createDepartment: (name: string) => request<Department>("POST", "/departments", { name }),
  rooms: () => request<Room[]>("GET", "/rooms"),
  createRoom: (number: string, floor?: number) => request<Room>("POST", "/rooms", { number, floor }),
  setRoomStatus: (id: number, status: RoomStatus) => request<Room>("PATCH", `/rooms/${id}/status`, { status }),
  tasks: (status?: TaskStatus) => request<Task[]>("GET", `/tasks${status ? `?status=${status}` : ""}`),
  createTask: (b: Partial<Task> & { title: string }) => request<Task>("POST", "/tasks", b),
  setTaskStatus: (id: number, status: TaskStatus) => request<Task>("PATCH", `/tasks/${id}/status`, { status }),
  dashboard: () => request<Dashboard>("GET", "/dashboard"),
};
