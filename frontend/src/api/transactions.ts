import client from './client';
import type { TransactionResponse, CreateTransactionRequest, UpdateTransactionRequest } from '../types/transaction';
import type { PageResponse } from '../types/pagination';

export const listTransactions = (params?: {
  from?: string; to?: string; includeDeleted?: boolean; page?: number; size?: number;
  sort?: string;
}) =>
  client.get<PageResponse<TransactionResponse>>('/transactions', { params }).then(res => res.data);

export const getTransaction = (id: number) =>
  client.get<TransactionResponse>(`/transactions/${id}`).then(res => res.data);

export const createTransaction = (data: CreateTransactionRequest) =>
  client.post<TransactionResponse>('/transactions', data).then(res => res.data);

export const updateTransaction = (id: number, data: UpdateTransactionRequest) =>
  client.put<TransactionResponse>(`/transactions/${id}`, data).then(res => res.data);

export const deleteTransaction = (id: number) =>
  client.delete<void>(`/transactions/${id}`);