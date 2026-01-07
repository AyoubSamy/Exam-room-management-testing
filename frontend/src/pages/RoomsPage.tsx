import { FormEvent, useEffect, useState } from 'react';
import useAuth from '../hooks/useAuth';
import { createRoom, deleteRoom, fetchRooms, Room } from '../services/roomService';

const RoomsPage = () => {
  const { role } = useAuth();
  const [rooms, setRooms] = useState<Room[]>([]);
  const [name, setName] = useState('');
  const [capacity, setCapacity] = useState(30);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    const load = async () => {
      try {
        const data = await fetchRooms();
        setRooms(data);
      } catch (err) {
        setError("Impossible de charger les salles");
      }
    };
    load();
  }, []);

  const handleCreate = async (event: FormEvent<HTMLFormElement>) => {
    event.preventDefault();
    try {
      const room = await createRoom({ name, capacity });
      setRooms((prev) => [...prev, room]);
      setName('');
      setCapacity(30);
    } catch (err) {
      setError("Création impossible");
    }
  };

  const handleDelete = async (id: number) => {
    if (!confirm('Supprimer la salle ?')) {
      return;
    }
    await deleteRoom(id);
    setRooms((prev) => prev.filter((room) => room.id !== id));
  };

  return (
    <section>
      <h2>Salles</h2>
      {error && <p style={{ color: 'red' }}>{error}</p>}
      <ul>
        {rooms.map((room) => (
          <li key={room.id} style={{ display: 'flex', alignItems: 'center', gap: '8px' }}>
            <span>
              {room.name} – capacité {room.capacity}
            </span>
            {role === 'ADMIN' && (
              <button onClick={() => handleDelete(room.id)}>Supprimer</button>
            )}
          </li>
        ))}
      </ul>
      {role === 'ADMIN' && (
        <form onSubmit={handleCreate} style={{ marginTop: '16px', display: 'flex', flexDirection: 'column', gap: '8px', maxWidth: '320px' }}>
          <h3>Ajouter une salle</h3>
          <label>
            Nom
            <input value={name} onChange={(e) => setName(e.target.value)} required />
          </label>
          <label>
            Capacité
            <input
              type="number"
              min={1}
              value={capacity}
              onChange={(e) => setCapacity(Number(e.target.value))}
              required
            />
          </label>
          <button type="submit">Créer</button>
        </form>
      )}
    </section>
  );
};

export default RoomsPage;
