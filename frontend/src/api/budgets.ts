import client from './client';
import type { BudgetResponse, CreateBudgetRequest, UpdateBudgetRequest } from '../types/budget';

// POST /api/budgets -> 201 (create/upsert)
export const createBudget = (data: CreateBudgetRequest) =>
  client.post<BudgetResponse>('/budgets', data).then((res) => res.data);

// GET /api/budgets/:id -> 200
export const getBudget = (id: number) =>
  client.get<BudgetResponse>(`/budgets/${id}`).then((res) => res.data);

// GET /api/budgets?yearMonth=YYYY-MM -> 200
export const listBudgets = (yearMonth: string) =>
  client.get<BudgetResponse[]>('/budgets', { params: { yearMonth } }).then((res) => res.data);

// PUT /api/budgets/:id -> 200
export const updateBudget = (id: number, data: UpdateBudgetRequest) =>
  client.put<BudgetResponse>(`/budgets/${id}`, data).then((res) => res.data);

// DELETE /api/budgets/:id -> 204
export const deleteBudget = (id: number) => client.delete<void>(`/budgets/${id}`);
