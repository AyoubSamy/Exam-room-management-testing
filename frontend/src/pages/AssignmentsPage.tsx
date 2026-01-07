import { FormEvent, useEffect, useState } from 'react';
import { assignRoom, Exam, fetchExams } from '../services/examService';
import { fetchRooms, Room } from '../services/roomService';

const AssignmentsPage = () => {
  const [exams, setExams] = useState<Exam[]>([]);
  const [rooms, setRooms] = useState<Room[]>([]);
  const [selectedExamId, setSelectedExamId] = useState<number | null>(null);
  const [selectedRoomId, setSelectedRoomId] = useState<number | null>(null);
  const [message, setMessage] = useState<string | null>(null);

  useEffect(() => {
    const load = async () => {
      const [examData, roomData] = await Promise.all([fetchExams(), fetchRooms()]);
      setExams(examData);
      setRooms(roomData);
    };
    load();
  }, []);

  const handleAssign = async (event: FormEvent<HTMLFormElement>) => {
    event.preventDefault();
    if (selectedExamId == null || selectedRoomId == null) {
      setMessage('Sélectionnez un examen et une salle');
      return;
    }
    try {
      const exam = await assignRoom(selectedExamId, selectedRoomId);
      setExams((prev) => prev.map((item) => (item.id === exam.id ? exam : item)));
      setMessage('Salle affectée avec succès');
    } catch (err) {
      setMessage('Erreur lors de l\'affectation');
    }
  };

  return (
    <section>
      <h2>Affectations</h2>
      <form onSubmit={handleAssign} style={{ display: 'flex', flexDirection: 'column', gap: '12px', maxWidth: '420px' }}>
        <label>
          Examen
          <select value={selectedExamId ?? ''} onChange={(e) => setSelectedExamId(e.target.value ? Number(e.target.value) : null)}>
            <option value="">Sélectionner un examen</option>
            {exams.map((exam) => (
              <option key={exam.id} value={exam.id}>
                {exam.moduleName} – {exam.startDateTime.replace('T', ' ')}
              </option>
            ))}
          </select>
        </label>
        <label>
          Salle
          <select value={selectedRoomId ?? ''} onChange={(e) => setSelectedRoomId(e.target.value ? Number(e.target.value) : null)}>
            <option value="">Sélectionner une salle</option>
            {rooms.map((room) => (
              <option key={room.id} value={room.id}>
                {room.name} – capacité {room.capacity}
              </option>
            ))}
          </select>
        </label>
        <button type="submit">Affecter</button>
        {message && <span>{message}</span>}
      </form>
      <div style={{ marginTop: '24px' }}>
        <h3>Résumé</h3>
        <ul>
          {exams.map((exam) => (
            <li key={exam.id}>
              {exam.moduleName} : {exam.roomName ?? 'Non assignée'}
            </li>
          ))}
        </ul>
      </div>
    </section>
  );
};

export default AssignmentsPage;
