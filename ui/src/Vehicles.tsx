import { useEffect, useState } from "react";
import { addVehicle, ApiError, deleteVehicle, getVehicles, updateOwner, type Vehicle } from "./api";
import { useAuth } from "./store";

const CATEGORIES = ["Car", "Motorcycle", "Truck"];

export default function Vehicles() {
  const logout = useAuth((s) => s.logout);
  const [vehicles, setVehicles] = useState<Vehicle[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  const [plate, setPlate] = useState("");
  const [owner, setOwner] = useState("");
  const [category, setCategory] = useState(CATEGORIES[0]);

  const [editing, setEditing] = useState<string | null>(null);
  const [editOwner, setEditOwner] = useState("");

  // one place to show any API error, with its status code
  function showError(err: unknown) {
    if (err instanceof ApiError) setError(`${err.status}: ${err.message}`);
    else setError("Cannot reach the server");
  }

  async function load() {
    try {
      setVehicles(await getVehicles());
    } catch (err) {
      showError(err);
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    load();
  }, []);

  async function handleAdd(e: React.FormEvent) {
    e.preventDefault();
    setError("");
    try {
      await addVehicle({ plateNumber: plate.trim(), ownerName: owner.trim(), category });
      setPlate("");
      setOwner("");
      await load();
    } catch (err) {
      showError(err); // 400 = missing data, 409 = plate already parked
    }
  }

  async function handleSave(plateNumber: string) {
    setError("");
    try {
      await updateOwner(plateNumber, editOwner.trim());
      setEditing(null);
      await load();
    } catch (err) {
      showError(err);
    }
  }

  async function handleDelete(plateNumber: string) {
    if (!window.confirm(`Remove ${plateNumber}?`)) return;
    setError("");
    try {
      await deleteVehicle(plateNumber);
      await load();
    } catch (err) {
      showError(err);
    }
  }

  return (
    <div className="mx-auto max-w-3xl space-y-6 px-4 py-8">
      <header className="flex items-center justify-between">
        <h1 className="text-2xl font-semibold">Parked vehicles</h1>
        <button onClick={logout} className="rounded border border-slate-300 px-3 py-1 text-sm">
          Log out
        </button>
      </header>

      <form onSubmit={handleAdd} className="grid gap-3 rounded-lg bg-white p-4 shadow sm:grid-cols-4">
        <input
          placeholder="Plate number"
          className="rounded border border-slate-300 px-3 py-2"
          value={plate}
          onChange={(e) => setPlate(e.target.value)}
        />
        <input
          placeholder="Owner name"
          className="rounded border border-slate-300 px-3 py-2"
          value={owner}
          onChange={(e) => setOwner(e.target.value)}
        />
        <select
          className="rounded border border-slate-300 px-3 py-2"
          value={category}
          onChange={(e) => setCategory(e.target.value)}
        >
          {CATEGORIES.map((c) => (
            <option key={c}>{c}</option>
          ))}
        </select>
        <button className="rounded bg-slate-900 px-3 py-2 text-white">Add vehicle</button>
      </form>

      {error && <p className="rounded bg-red-50 p-3 text-sm text-red-700">{error}</p>}

      <div className="overflow-x-auto rounded-lg bg-white shadow">
        <table className="w-full text-left text-sm">
          <thead className="border-b bg-slate-50">
            <tr>
              <th className="p-3">Plate</th>
              <th className="p-3">Owner</th>
              <th className="p-3">Category</th>
              <th className="p-3"></th>
            </tr>
          </thead>
          <tbody>
            {loading && (
              <tr>
                <td className="p-3" colSpan={4}>Loading...</td>
              </tr>
            )}
            {!loading && vehicles.length === 0 && (
              <tr>
                <td className="p-3 text-slate-500" colSpan={4}>No vehicles yet.</td>
              </tr>
            )}
            {vehicles.map((v) => (
              <tr key={v.plateNumber} className="border-b last:border-0">
                <td className="p-3 font-medium">{v.plateNumber}</td>
                <td className="p-3">
                  {editing === v.plateNumber ? (
                    <input
                      className="w-full rounded border border-slate-300 px-2 py-1"
                      value={editOwner}
                      onChange={(e) => setEditOwner(e.target.value)}
                    />
                  ) : (
                    v.ownerName
                  )}
                </td>
                <td className="p-3">{v.category}</td>
                <td className="space-x-2 p-3 text-right">
                  {editing === v.plateNumber ? (
                    <>
                      <button onClick={() => handleSave(v.plateNumber)} className="text-emerald-700">Save</button>
                      <button onClick={() => setEditing(null)} className="text-slate-500">Cancel</button>
                    </>
                  ) : (
                    <>
                      <button
                        onClick={() => {
                          setEditing(v.plateNumber);
                          setEditOwner(v.ownerName);
                        }}
                        className="text-slate-700"
                      >
                        Edit
                      </button>
                      <button onClick={() => handleDelete(v.plateNumber)} className="text-red-700">Delete</button>
                    </>
                  )}
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  );
}
