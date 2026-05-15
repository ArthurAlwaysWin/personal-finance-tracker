import { useState, useEffect } from 'react';
import { Plus, Download } from 'lucide-react';
import { useSearchParams } from 'react-router-dom';
import { deleteTransaction } from '../../api/transactions';
import { listCategories } from '../../api/categories';
import { listAccounts } from '../../api/accounts';
import { useToast } from '../../components/shared/ToastContainer';
import { Button } from '../../components/shared/Button';
import { Skeleton } from '../../components/shared/Skeleton';
import { EmptyState } from '../../components/shared/EmptyState';
import { ConfirmDialog } from '../../components/shared/ConfirmDialog';
import { DateGroupHeader } from './DateGroupHeader';
import { TransactionRow } from './TransactionRow';
import { TransactionFormModal } from './TransactionFormModal';
import { TransactionSearchBar } from './TransactionSearchBar';
import { TransactionFilterPanel } from './TransactionFilterPanel';
import { ActiveFilterChips } from './ActiveFilterChips';
import { ExportDialog } from '../../components/export/ExportDialog';
import { useTransactionSearch } from '../../hooks/useTransactions';
import { useExport } from '../../hooks/useExport';
import type { TransactionResponse } from '../../types/transaction';
import type { TransactionSearchRequest } from '../../types/transaction';
import type { CategoryResponse } from '../../types/category';
import type { AccountResponse } from '../../types/account';
import type { ExportRequest } from '../../types/export';

export function TransactionListPage() {
  const [showForm, setShowForm] = useState(false);
  const [showExport, setShowExport] = useState(false);
  const [editingTransaction, setEditingTransaction] = useState<TransactionResponse | null>(null);
  const [deletingTransaction, setDeletingTransaction] = useState<TransactionResponse | null>(null);
  const [categories, setCategories] = useState<CategoryResponse[]>([]);
  const [accounts, setAccounts] = useState<AccountResponse[]>([]);
  const [urlSearchParams] = useSearchParams();

  const { addToast } = useToast();
  const { isExporting, exportData } = useExport();

  const {
    transactions,
    totalElements,
    totalPages,
    isLoading,
    searchParams,
    updateSearch,
    updateFilter,
    clearFilter,
    clearAllFilters,
    getActiveFilters,
    setPage
  } = useTransactionSearch();

  useEffect(() => {
    const fetchCategoriesAndAccounts = async () => {
      try {
        const [categoriesData, accountsData] = await Promise.all([
          listCategories({ size: 100 }),
          listAccounts({ size: 100 })
        ]);
        setCategories(categoriesData.content);
        setAccounts(accountsData.content);

        // Pre-populate category filter from URL param (e.g., from pie chart click)
        const categoryParam = urlSearchParams.get('category');
        if (categoryParam) {
          const matchingCategory = categoriesData.content.find(
            (c: CategoryResponse) => c.name === categoryParam
          );
          if (matchingCategory) {
            updateFilter('categoryId', matchingCategory.id);
          }
        }
      } catch {
        addToast('Failed to load categories or accounts', 'error');
      }
    };
    fetchCategoriesAndAccounts();
  }, [addToast, urlSearchParams, updateFilter]);

  const handleDelete = async () => {
    if (!deletingTransaction) return;
    try {
      await deleteTransaction(deletingTransaction.id);
      addToast('Transaction deleted successfully', 'success');
      setDeletingTransaction(null);
      // Refresh the search results
      setPage(0);
    } catch {
      addToast('Failed to delete transaction. Please try again.', 'error');
    }
  };

  const handleSaved = () => {
    setPage(0);
  };

  const handleExport = async (request: ExportRequest) => {
    try {
      await exportData(request);
      addToast('Export completed successfully', 'success');
    } catch {
      addToast('Export failed. Please try again.', 'error');
    }
  };

  const grouped = transactions.reduce<Record<string, TransactionResponse[]>>((acc, t) => {
    (acc[t.date] = acc[t.date] || []).push(t);
    return acc;
  }, {});
  const sortedDates = Object.keys(grouped).sort((a, b) => b.localeCompare(a));

  if (isLoading) {
    return (
      <div className="space-y-4">
        <div className="flex items-center justify-between mb-6">
          <h1 className="text-xl font-semibold text-gray-900 dark:text-gray-100">Transactions</h1>
          <Button variant="primary" disabled>
            <Plus className="h-4 w-4" />
            Add Transaction
          </Button>
        </div>
        {[...Array(5)].map((_, i) => (
          <div key={i} className="flex items-center py-3 px-1">
            <Skeleton variant="circle" className="w-8 h-8" />
            <div className="flex-1 ml-3 space-y-2">
              <Skeleton className="w-3/4 h-4" />
              <Skeleton className="w-1/2 h-3" />
            </div>
            <Skeleton className="w-20 h-4" />
          </div>
        ))}
      </div>
    );
  }

  return (
    <div className="space-y-4">
      <div className="flex items-center justify-between mb-6">
        <h1 className="text-xl font-semibold text-gray-900 dark:text-gray-100">Transactions</h1>
        <div className="flex items-center gap-3">
          <Button variant="secondary" onClick={() => setShowExport(true)}>
            <Download className="h-4 w-4" />
            Export
          </Button>
          <Button variant="primary" onClick={() => setShowForm(true)}>
            <Plus className="h-4 w-4" />
            Add Transaction
          </Button>
        </div>
      </div>

      <div className="flex items-center gap-4">
        <TransactionSearchBar
          value={searchParams.query ?? ''}
          onChange={updateSearch}
        />
        <TransactionFilterPanel
          filters={searchParams}
          onFilterChange={updateFilter}
          categories={categories.map(c => ({ id: c.id, name: c.name }))}
          accounts={accounts.map(a => ({ id: a.id, name: a.name }))}
        />
      </div>

      <ActiveFilterChips
        filters={getActiveFilters()}
        onRemove={(key) => clearFilter(key as keyof TransactionSearchRequest)}
        onClearAll={clearAllFilters}
      />

      {transactions.length === 0 ? (
        <EmptyState
          heading="No transactions found"
          body="Try adjusting your search or filters to find what you're looking for."
          ctaLabel="Clear Filters"
          onCtaClick={clearAllFilters}
        />
      ) : (
        <>
          <div className="space-y-1">
            {sortedDates.map(date => (
              <div key={date}>
                <DateGroupHeader date={date} />
                {grouped[date].map(t => (
                  <TransactionRow
                    key={t.id}
                    transaction={t}
                    onEdit={(t) => {
                      setEditingTransaction(t);
                      setShowForm(true);
                    }}
                    onDelete={(t) => setDeletingTransaction(t)}
                    searchQuery={searchParams.query}
                  />
                ))}
              </div>
            ))}
          </div>

          {/* Pagination */}
          <div className="flex items-center justify-between mt-6">
            <div className="text-sm text-gray-500 dark:text-gray-400">
              Showing {transactions.length} of {totalElements} transactions
            </div>
            <div className="flex items-center gap-2">
              <Button
                variant="secondary"
                size="sm"
                onClick={() => setPage((searchParams.page ?? 0) - 1)}
                disabled={(searchParams.page ?? 0) === 0}
              >
                Previous
              </Button>
              <span className="text-sm text-gray-600 dark:text-gray-300">
                Page {(searchParams.page ?? 0) + 1} of {totalPages}
              </span>
              <Button
                variant="secondary"
                size="sm"
                onClick={() => setPage((searchParams.page ?? 0) + 1)}
                disabled={(searchParams.page ?? 0) >= totalPages - 1}
              >
                Next
              </Button>
            </div>
          </div>
        </>
      )}

      <TransactionFormModal
        isOpen={showForm}
        onClose={() => {
          setShowForm(false);
          setEditingTransaction(null);
        }}
        transaction={editingTransaction}
        onSaved={handleSaved}
      />

      <ConfirmDialog
        isOpen={!!deletingTransaction}
        onClose={() => setDeletingTransaction(null)}
        onConfirm={handleDelete}
        title="Delete transaction"
        message="This will remove the transaction from your records. This action cannot be undone."
        confirmLabel="Delete"
      />

      <ExportDialog
        isOpen={showExport}
        onClose={() => setShowExport(false)}
        currentFilters={searchParams}
        onExport={handleExport}
        isExporting={isExporting}
      />
    </div>
  );
}