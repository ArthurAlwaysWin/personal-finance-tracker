import client from './client';
import type {
  CreateExchangeRateRequest,
  ExchangeRateResponse,
  UpdateExchangeRateRequest,
} from '../types/exchangeRate';

export const listExchangeRates = () =>
  client.get<ExchangeRateResponse[]>('/exchange-rates').then((res) => res.data);

export const createExchangeRate = (data: CreateExchangeRateRequest) =>
  client.post<ExchangeRateResponse>('/exchange-rates', data).then((res) => res.data);

export const updateExchangeRate = (id: number, data: UpdateExchangeRateRequest) =>
  client.put<ExchangeRateResponse>(`/exchange-rates/${id}`, data).then((res) => res.data);
