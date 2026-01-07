import apiClient from './apiClient';

export interface Room {
  id: number;
  name: string;
  capacity: number;
}

export interface RoomPayload {
  name: string;
  capacity: number;
}

export const fetchRooms = async (): Promise<Room[]> => {
  const response = await apiClient.get<Room[]>('/rooms');
  return response.data;
};

export const createRoom = async (payload: RoomPayload): Promise<Room> => {
  const response = await apiClient.post<Room>('/rooms', payload);
  return response.data;
};

export const deleteRoom = async (id: number): Promise<void> => {
  await apiClient.delete(`/rooms/${id}`);
};
