import client from './client';
import type { PageResponse } from '../types/pagination';
import type {
  CreateTransferRequest,
  TransferPairResponse,
  TransferResponse,
} from '../types/transfer';

export const listTransfers = (params?: { accountId?: number; page?: number; size?: number }) =>
  client.get<PageResponse<TransferResponse>>('/transfers', { params }).then((res) => res.data);

export const getTransfer = (id: number) =>
  client.get<TransferResponse>(`/transfers/${id}`).then((res) => res.data);

export const getTransferPair = (id: number) =>
  client.get<TransferPairResponse>(`/transfers/${id}/pair`).then((res) => res.data);

export const createTransfer = (data: CreateTransferRequest) =>
  client.post<TransferResponse>('/transfers', data).then((res) => res.data);
