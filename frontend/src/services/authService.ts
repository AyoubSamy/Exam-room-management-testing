import apiClient from './apiClient';
import { UserRole } from '../context/AuthContext';

interface LoginRequest {
  username: string;
  password: string;
}

interface LoginResponse {
  token: string;
  role: Exclude<UserRole, null>;
}

export const login = async (credentials: LoginRequest): Promise<LoginResponse> => {
  const response = await apiClient.post<LoginResponse>('/auth/login', credentials);
  return response.data;
};
