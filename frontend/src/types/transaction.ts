export type TransactionType = 'INCOME' | 'EXPENSE';

export interface TransactionResponse {
  id: number;
  type: TransactionType;
  amount: number;
  categoryId: number;
  categoryName: string;
  accountId: number;
  accountName: string;
  date: string;
  notes: string | null;
  createdAt: string;
  updatedAt: string;
  highlightedNotes?: string;
}

export interface CreateTransactionRequest {
  type: TransactionType;
  amount: number;
  categoryId: number;
  accountId: number;
  date: string;
  notes?: string;
}

export interface UpdateTransactionRequest {
  amount: number;
  categoryId: number;
  accountId: number;
  date: string;
  notes?: string;
}

export interface TransactionSearchRequest {
  query?: string;
  categoryId?: number;
  accountId?: number;
  minAmount?: number;
  maxAmount?: number;
  startDate?: string;
  endDate?: string;
  page?: number;
  size?: number;
  sortBy?: string;
  sortDirection?: 'ASC' | 'DESC';
}

export interface ActiveFilter {
  key: string;
  label: string;
  value: string | number;
  type: 'category' | 'account' | 'amount' | 'date' | 'search';
}
