import client from './client';
import type {
  TransactionResponse,
  CreateTransactionRequest,
  UpdateTransactionRequest,
  TransactionSearchRequest,
} from '../types/transaction';
import type { PageResponse } from '../types/pagination';

export const listTransactions = (params?: {
  from?: string;
  to?: string;
  includeDeleted?: boolean;
  page?: number;
  size?: number;
  sort?: string;
}) =>
  client
    .get<PageResponse<TransactionResponse>>('/transactions', { params })
    .then((res) => res.data);

export const getTransaction = (id: number) =>
  client.get<TransactionResponse>(`/transactions/${id}`).then((res) => res.data);

export const createTransaction = (data: CreateTransactionRequest) =>
  client.post<TransactionResponse>('/transactions', data).then((res) => res.data);

export const updateTransaction = (id: number, data: UpdateTransactionRequest) =>
  client.put<TransactionResponse>(`/transactions/${id}`, data).then((res) => res.data);

export const deleteTransaction = (id: number) => client.delete<void>(`/transactions/${id}`);

export const searchTransactions = (params: TransactionSearchRequest) => {
  const queryParams = new URLSearchParams();

  if (params.query) queryParams.set('query', params.query);
  if (params.categoryId) queryParams.set('categoryId', params.categoryId.toString());
  if (params.accountId) queryParams.set('accountId', params.accountId.toString());
  if (params.minAmount !== undefined) queryParams.set('minAmount', params.minAmount.toString());
  if (params.maxAmount !== undefined) queryParams.set('maxAmount', params.maxAmount.toString());
  if (params.startDate) queryParams.set('startDate', params.startDate);
  if (params.endDate) queryParams.set('endDate', params.endDate);
  if (params.page !== undefined) queryParams.set('page', params.page.toString());
  if (params.size !== undefined) queryParams.set('size', params.size.toString());
  if (params.sortBy) queryParams.set('sortBy', params.sortBy);
  if (params.sortDirection) queryParams.set('sortDirection', params.sortDirection);

  return client
    .get<PageResponse<TransactionResponse>>(`/transactions/search?${queryParams.toString()}`)
    .then((res) => res.data);
};
