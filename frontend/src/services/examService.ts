import apiClient from './apiClient';

export interface Exam {
  id: number;
  moduleName: string;
  startDateTime: string;
  endDateTime: string;
  durationMinutes: number;
  studentCount: number;
  roomId: number | null;
  roomName: string | null;
}

export interface ExamPayload {
  moduleName: string;
  startDateTime: string;
  durationMinutes: number;
  studentCount: number;
  roomId?: number | null;
}

export const fetchExams = async (): Promise<Exam[]> => {
  const response = await apiClient.get<Exam[]>('/exams');
  return response.data;
};

export const createExam = async (payload: ExamPayload): Promise<Exam> => {
  const response = await apiClient.post<Exam>('/exams', payload);
  return response.data;
};

export const assignRoom = async (examId: number, roomId: number): Promise<Exam> => {
  const response = await apiClient.post<Exam>(`/exams/${examId}/assign`, { roomId });
  return response.data;
};
