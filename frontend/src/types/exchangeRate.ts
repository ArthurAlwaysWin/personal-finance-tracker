export interface ExchangeRateResponse {
  id: number;
  fromCurrency: string;
  toCurrency: string;
  rate: string;
  active: boolean;
  createdAt: string;
  updatedAt: string;
}

export interface CreateExchangeRateRequest {
  fromCurrency: string;
  toCurrency: string;
  rate: number;
}

export interface UpdateExchangeRateRequest {
  rate: number;
  active: boolean;
}
