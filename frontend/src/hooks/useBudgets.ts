import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { listBudgets, createBudget, updateBudget, deleteBudget } from '../api/budgets';
import type { BudgetResponse, CreateBudgetRequest, UpdateBudgetRequest } from '../types/budget';

export function useBudgets(yearMonth: string) {
  return useQuery({
    queryKey: ['budgets', yearMonth],
    queryFn: () => listBudgets(yearMonth),
    staleTime: 30_000,
  });
}

export function useCreateBudget() {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (data: CreateBudgetRequest) => createBudget(data),
    onSuccess: (newBudget) => {
      queryClient.invalidateQueries({ queryKey: ['budgets', newBudget.yearMonth] });
    },
  });
}

export function useUpdateBudget() {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: ({ id, data }: { id: number; data: UpdateBudgetRequest }) =>
      updateBudget(id, data),
    onSuccess: (updatedBudget) => {
      queryClient.invalidateQueries({ queryKey: ['budgets', updatedBudget.yearMonth] });
    },
  });
}

export function useDeleteBudget() {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (id: number) => deleteBudget(id),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['budgets'] });
    },
  });
}
