import client from './client';
import type { AccountResponse, CreateAccountRequest, UpdateAccountRequest } from '../types/account';
import type { PageResponse } from '../types/pagination';

export const listAccounts = (params?: { includeDeleted?: boolean; page?: number; size?: number }) =>
  client.get<PageResponse<AccountResponse>>('/accounts', { params }).then((res) => res.data);

export const getAccount = (id: number) =>
  client.get<AccountResponse>(`/accounts/${id}`).then((res) => res.data);

export const createAccount = (data: CreateAccountRequest) =>
  client.post<AccountResponse>('/accounts', data).then((res) => res.data);

export const updateAccount = (id: number, data: UpdateAccountRequest) =>
  client.put<AccountResponse>(`/accounts/${id}`, data).then((res) => res.data);

export const deleteAccount = (id: number) => client.delete<void>(`/accounts/${id}`);
