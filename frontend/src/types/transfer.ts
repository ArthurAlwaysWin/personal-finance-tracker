import type { TransactionResponse } from './transaction';

export interface TransferResponse {
  id: number;
  sourceAccountId: number;
  sourceAccountName: string;
  destinationAccountId: number;
  destinationAccountName: string;
  amount: number;
  description: string | null;
  transferDate: string;
  debitTransactionId: number;
  creditTransactionId: number;
  deleted: boolean;
  createdAt: string;
  updatedAt: string;
}

export interface CreateTransferRequest {
  sourceAccountId: number;
  destinationAccountId: number;
  amount: number;
  description?: string;
}

export interface TransferPairResponse {
  transferId: number;
  amount: number;
  transferDate: string;
  description: string | null;
  debitTransaction: TransactionResponse;
  creditTransaction: TransactionResponse;
}
