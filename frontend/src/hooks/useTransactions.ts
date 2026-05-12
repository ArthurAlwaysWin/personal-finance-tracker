import { useMutation, useQueryClient } from '@tanstack/react-query';
import { createTransaction } from '../api/transactions';
import type { CreateTransactionRequest, TransactionResponse } from '../types/transaction';

export function useCreateTransaction() {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (data: CreateTransactionRequest) => createTransaction(data),
    onSuccess: (newTransaction: TransactionResponse) => {
      queryClient.invalidateQueries({ queryKey: ['transactions'] });

      if (newTransaction.type === 'EXPENSE') {
        const yearMonth = newTransaction.date.substring(0, 7);
        queryClient.invalidateQueries({ queryKey: ['budgets', yearMonth] });
      }
    },
  });
}
