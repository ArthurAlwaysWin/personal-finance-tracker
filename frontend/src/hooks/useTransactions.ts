import { useMutation, useQueryClient, useQuery } from '@tanstack/react-query';
import { useState, useEffect, useCallback } from 'react';
import { createTransaction, searchTransactions } from '../api/transactions';
import type {
  CreateTransactionRequest,
  TransactionResponse,
  TransactionSearchRequest,
  ActiveFilter,
} from '../types/transaction';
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
        queryClient.setQueryData(['budgets', context.yearMonth], context.previousBudgets);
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

export function useTransactionSearch() {
  const [searchParams, setSearchParams] = useState<TransactionSearchRequest>({
    page: 0,
    size: 20,
    sortBy: 'date',
    sortDirection: 'DESC',
  });
  const [debouncedQuery, setDebouncedQuery] = useState(searchParams.query);

  // Debounce search query by 300ms
  useEffect(() => {
    const timer = setTimeout(() => {
      setDebouncedQuery(searchParams.query);
    }, 300);
    return () => clearTimeout(timer);
  }, [searchParams.query]);

  const { data, isLoading, error } = useQuery({
    queryKey: ['transactions', 'search', { ...searchParams, query: debouncedQuery }],
    queryFn: () => searchTransactions({ ...searchParams, query: debouncedQuery }),
    enabled: true,
  });

  const updateSearch = useCallback((query: string) => {
    setSearchParams((prev) => ({ ...prev, query, page: 0 }));
  }, []);

  const updateFilter = useCallback(
    (key: keyof TransactionSearchRequest, value: string | number | undefined) => {
      setSearchParams((prev) => ({ ...prev, [key]: value, page: 0 }));
    },
    []
  );

  const clearFilter = useCallback((key: keyof TransactionSearchRequest) => {
    setSearchParams((prev) => {
      const next = { ...prev };
      delete next[key];
      return { ...next, page: 0 };
    });
  }, []);

  const clearAllFilters = useCallback(() => {
    setSearchParams({
      page: 0,
      size: 20,
      sortBy: 'date',
      sortDirection: 'DESC',
    });
  }, []);

  const getActiveFilters = (): ActiveFilter[] => {
    const filters: ActiveFilter[] = [];
    if (searchParams.query) {
      filters.push({ key: 'query', label: 'Search', value: searchParams.query, type: 'search' });
    }
    if (searchParams.categoryId) {
      filters.push({
        key: 'categoryId',
        label: 'Category',
        value: searchParams.categoryId,
        type: 'category',
      });
    }
    if (searchParams.accountId) {
      filters.push({
        key: 'accountId',
        label: 'Account',
        value: searchParams.accountId,
        type: 'account',
      });
    }
    if (searchParams.minAmount || searchParams.maxAmount) {
      const label =
        searchParams.minAmount && searchParams.maxAmount
          ? `$${searchParams.minAmount} - $${searchParams.maxAmount}`
          : searchParams.minAmount
            ? `Min $${searchParams.minAmount}`
            : `Max $${searchParams.maxAmount}`;
      filters.push({ key: 'amount', label: 'Amount', value: label, type: 'amount' });
    }
    if (searchParams.startDate || searchParams.endDate) {
      const label =
        searchParams.startDate && searchParams.endDate
          ? `${searchParams.startDate} to ${searchParams.endDate}`
          : searchParams.startDate
            ? `From ${searchParams.startDate}`
            : `Until ${searchParams.endDate}`;
      filters.push({ key: 'date', label: 'Date', value: label, type: 'date' });
    }
    return filters;
  };

  return {
    transactions: data?.content ?? [],
    totalElements: data?.totalElements ?? 0,
    totalPages: data?.totalPages ?? 0,
    isLoading,
    error,
    searchParams,
    updateSearch,
    updateFilter,
    clearFilter,
    clearAllFilters,
    getActiveFilters,
    setPage: (page: number) => setSearchParams((prev) => ({ ...prev, page })),
  };
}
