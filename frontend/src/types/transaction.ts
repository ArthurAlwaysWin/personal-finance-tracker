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