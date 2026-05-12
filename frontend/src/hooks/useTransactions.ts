import { useMutation, useQueryClient } from '@tanstack/react-query';
import { createTransaction } from '../api/transactions';
import type { CreateTransactionRequest, TransactionResponse } from '../types/transaction';
import type { BudgetResponse } from '../types/budget';

export function useCreateTransaction() {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (data: CreateTransactionRequest) => createTransaction(data),

    onMutate: async (variables) => {
      if (variables.type !== 'EXPENSE') return;

      const yearMonth = variables.date.substring(0, 7);
      await queryClient.cancelQueries({ queryKey: ['budgets', yearMonth] });

      const previousBudgets = queryClient.getQueryData<BudgetResponse[]>(['budgets', yearMonth]);

      queryClient.setQueryData<BudgetResponse[]>(['budgets', yearMonth], (old) => {
        if (!old) return old;

        return old.map((budget) => {
          if (budget.categoryId !== variables.categoryId) return budget;

          const newSpent = budget.spent + variables.amount;
          const newRemaining = budget.amount - newSpent;
          const newProgress = (newSpent / budget.amount) * 100;

          return {
            ...budget,
            spent: newSpent,
            remaining: newRemaining,
            progressPercentage: newProgress,
          };
        });
      });

      return { previousBudgets, yearMonth };
    },

    onError: (_err, _variables, context) => {
      if (context?.previousBudgets && context?.yearMonth) {
        queryClient.setQueryData(
          ['budgets', context.yearMonth],
          context.previousBudgets
        );
      }
    },

    onSuccess: (newTransaction: TransactionResponse) => {
      queryClient.invalidateQueries({ queryKey: ['transactions'] });

      if (newTransaction.type === 'EXPENSE') {
        const yearMonth = newTransaction.date.substring(0, 7);
        queryClient.invalidateQueries({ queryKey: ['budgets', yearMonth] });
      }
    },
  });
}
