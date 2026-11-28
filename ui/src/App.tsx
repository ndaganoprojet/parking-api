import { useAuth } from "./store";
import Login from "./Login";
import Vehicles from "./Vehicles";

export default function App() {
  const token = useAuth((s) => s.token);
  return (
    <div className="min-h-screen bg-slate-100 text-slate-900">
      {token ? <Vehicles /> : <Login />}
    </div>
  );
}
