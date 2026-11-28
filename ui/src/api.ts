import { useAuth } from "./store";

const BASE = import.meta.env.VITE_API_URL ?? "http://localhost:8081";

export type Vehicle = {
  plateNumber: string;
  ownerName: string;
  category: string | null;
};

// An error that remembers the HTTP status (400, 401, 404, 409...)
export class ApiError extends Error {
  status: number;
  constructor(status: number, message: string) {
    super(message);
    this.status = status;
  }
}

async function request<T>(path: string, options: RequestInit = {}): Promise<T> {
  const token = useAuth.getState().token;

  const res = await fetch(`${BASE}${path}`, {
    ...options,
    headers: {
      "Content-Type": "application/json",
      ...(token ? { Authorization: `Bearer ${token}` } : {}),
    },
  });

  // token expired or rejected: send the user back to the login page
  if (res.status === 401 && token) useAuth.getState().logout();

  if (!res.ok) {
    let message = `Request failed (${res.status})`;
    try {
      const body = await res.json();
      if (body.message) message = body.message;
    } catch {
      // the body was not JSON, keep the default message
    }
    throw new ApiError(res.status, message);
  }

  if (res.status === 204) return undefined as T; // DELETE returns no body
  return res.json() as Promise<T>;
}

export const login = (username: string, password: string) =>
  request<{ token: string }>("/auth/login", {
    method: "POST",
    body: JSON.stringify({ username, password }),
  });

export const getVehicles = () => request<Vehicle[]>("/vehicles");

export const addVehicle = (vehicle: Vehicle) =>
  request<Vehicle>("/vehicles", { method: "POST", body: JSON.stringify(vehicle) });

export const updateOwner = (plate: string, ownerName: string) =>
  request<Vehicle>(`/vehicles/${encodeURIComponent(plate)}`, {
    method: "PUT",
    body: JSON.stringify({ ownerName }),
  });

export const deleteVehicle = (plate: string) =>
  request<void>(`/vehicles/${encodeURIComponent(plate)}`, { method: "DELETE" });
