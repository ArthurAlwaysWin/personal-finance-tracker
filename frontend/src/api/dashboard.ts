import client from './client';
import type { DashboardResponse } from '../types/dashboard';

export const getDashboard = () =>
  client.get<DashboardResponse>('/dashboard').then((res) => res.data);
