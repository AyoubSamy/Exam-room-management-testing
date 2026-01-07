import { FormEvent, useEffect, useState } from 'react';
import useAuth from '../hooks/useAuth';
import { Exam, createExam, fetchExams } from '../services/examService';
import { fetchRooms, Room } from '../services/roomService';

const ExamsPage = () => {
  const { role } = useAuth();
  const [exams, setExams] = useState<Exam[]>([]);
  const [rooms, setRooms] = useState<Room[]>([]);
  const [moduleName, setModuleName] = useState('');
  const [startDate, setStartDate] = useState('');
  const [duration, setDuration] = useState(90);
  const [studentCount, setStudentCount] = useState(30);
  const [roomId, setRoomId] = useState<number | null>(null);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    const load = async () => {
      try {
        const [examData, roomData] = await Promise.all([fetchExams(), fetchRooms()]);
        setExams(examData);
        setRooms(roomData);
      } catch (err) {
        setError("Impossible de charger les examens");
      }
    };
    load();
  }, []);

  const handleCreate = async (event: FormEvent<HTMLFormElement>) => {
    event.preventDefault();
    try {
      const payloadRoomId = roomId ?? undefined;
      const exam = await createExam({
        moduleName,
        startDateTime: startDate,
        durationMinutes: duration,
        studentCount,
        roomId: payloadRoomId
      });
      setExams((prev) => [...prev, exam]);
      setModuleName('');
      setStartDate('');
      setDuration(90);
      setStudentCount(30);
      setRoomId(null);
    } catch (err) {
      setError("Création impossible");
    }
  };

  return (
    <section>
      <h2>Examens</h2>
      {error && <p style={{ color: 'red' }}>{error}</p>}
      <table style={{ width: '100%', borderCollapse: 'collapse' }}>
        <thead>
          <tr>
            <th>Module</th>
            <th>Début</th>
            <th>Fin</th>
            <th>Durée</th>
            <th>Étudiants</th>
            <th>Salle</th>
          </tr>
        </thead>
        <tbody>
          {exams.map((exam) => (
            <tr key={exam.id}>
              <td>{exam.moduleName}</td>
              <td>{exam.startDateTime.replace('T', ' ')}</td>
              <td>{exam.endDateTime.replace('T', ' ')}</td>
              <td>{exam.durationMinutes} min</td>
              <td>{exam.studentCount}</td>
              <td>{exam.roomName ?? 'Non assignée'}</td>
            </tr>
          ))}
        </tbody>
      </table>
      {role === 'ADMIN' && (
        <form onSubmit={handleCreate} style={{ marginTop: '16px', display: 'grid', gap: '8px', maxWidth: '480px' }}>
          <h3>Créer un examen</h3>
          <label>
            Module
            <input value={moduleName} onChange={(e) => setModuleName(e.target.value)} required />
          </label>
          <label>
            Date et heure de début
            <input type="datetime-local" value={startDate} onChange={(e) => setStartDate(e.target.value)} required />
          </label>
          <label>
            Durée (minutes)
            <input type="number" min={30} value={duration} onChange={(e) => setDuration(Number(e.target.value))} required />
          </label>
          <label>
            Nombre d'étudiants
            <input type="number" min={1} value={studentCount} onChange={(e) => setStudentCount(Number(e.target.value))} required />
          </label>
          <label>
            Salle
            <select value={roomId ?? ''} onChange={(e) => setRoomId(e.target.value ? Number(e.target.value) : null)}>
              <option value="">Non assignée</option>
              {rooms.map((room) => (
                <option key={room.id} value={room.id}>
                  {room.name} (capacité {room.capacity})
                </option>
              ))}
            </select>
          </label>
          <button type="submit">Créer</button>
        </form>
      )}
    </section>
  );
};

export default ExamsPage;
