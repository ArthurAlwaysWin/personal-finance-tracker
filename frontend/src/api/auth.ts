import client from './client';
import type {
  AuthResponse,
  LoginRequest,
  RegisterRequest,
  RefreshTokenRequest,
  UserResponse,
} from '../types/auth';

export const register = (data: RegisterRequest) =>
  client.post<AuthResponse>('/auth/register', data).then((res) => res.data);

export const login = (data: LoginRequest) =>
  client.post<AuthResponse>('/auth/login', data).then((res) => res.data);

export const refreshToken = (data: RefreshTokenRequest) =>
  client.post<AuthResponse>('/auth/refresh', data).then((res) => res.data);

export const logout = (data: RefreshTokenRequest) => client.post<void>('/auth/logout', data);

export const getMe = () => client.get<UserResponse>('/auth/me').then((res) => res.data);
