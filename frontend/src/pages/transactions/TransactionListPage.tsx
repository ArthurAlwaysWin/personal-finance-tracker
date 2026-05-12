import { useState, useEffect, useCallback, useRef } from 'react';
import { Plus } from 'lucide-react';
import { listTransactions, deleteTransaction } from '../../api/transactions';
import { useInfiniteScroll } from '../../hooks/useInfiniteScroll';
import { useToast } from '../../components/shared/ToastContainer';
import { Button } from '../../components/shared/Button';
import { Skeleton } from '../../components/shared/Skeleton';
import { EmptyState } from '../../components/shared/EmptyState';
import { ConfirmDialog } from '../../components/shared/ConfirmDialog';
import { DateGroupHeader } from './DateGroupHeader';
import { TransactionRow } from './TransactionRow';
import { TransactionFormModal } from './TransactionFormModal';
import type { TransactionResponse } from '../../types/transaction';

export function TransactionListPage() {
  const [transactions, setTransactions] = useState<TransactionResponse[]>([]);
  const [hasMore, setHasMore] = useState(true);
  const [isLoading, setIsLoading] = useState(true);
  const [isLoadingMore, setIsLoadingMore] = useState(false);
  const pageRef = useRef(0);

  const [showForm, setShowForm] = useState(false);
  const [editingTransaction, setEditingTransaction] = useState<TransactionResponse | null>(null);
  const [deletingTransaction, setDeletingTransaction] = useState<TransactionResponse | null>(null);

  const { addToast } = useToast();

  const fetchTransactions = useCallback(async (page: number, append: boolean = false) => {
    try {
      const response = await listTransactions({ page, size: 20, sort: 'date,desc' });
      if (append) {
        setTransactions(prev => [...prev, ...response.content]);
      } else {
        setTransactions(response.content);
      }
      setHasMore(!response.last);
    } catch (error) {
      addToast('Failed to load transactions. Please try again.', 'error');
    } finally {
      setIsLoading(false);
      setIsLoadingMore(false);
    }
  }, [addToast]);

  useEffect(() => {
    fetchTransactions(0);
  }, [fetchTransactions]);

  const loadMore = useCallback(() => {
    if (isLoadingMore || !hasMore) return;
    setIsLoadingMore(true);
    pageRef.current += 1;
    fetchTransactions(pageRef.current, true);
  }, [fetchTransactions, isLoadingMore, hasMore]);

  const sentinelRef = useInfiniteScroll(loadMore, hasMore);

  const handleDelete = async () => {
    if (!deletingTransaction) return;
    try {
      await deleteTransaction(deletingTransaction.id);
      setTransactions(prev => prev.filter(t => t.id !== deletingTransaction.id));
      addToast('Transaction deleted successfully', 'success');
      setDeletingTransaction(null);
    } catch (error) {
      addToast('Failed to delete transaction. Please try again.', 'error');
    }
  };

  const handleSaved = () => {
    setIsLoading(true);
    pageRef.current = 0;
    fetchTransactions(0);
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
          <h1 className="text-xl font-semibold text-gray-900">Transactions</h1>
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

  if (transactions.length === 0) {
    return (
      <div>
        <div className="flex items-center justify-between mb-6">
          <h1 className="text-xl font-semibold text-gray-900">Transactions</h1>
          <Button variant="primary" onClick={() => setShowForm(true)}>
            <Plus className="h-4 w-4" />
            Add Transaction
          </Button>
        </div>
        <EmptyState
          heading="No transactions yet"
          body="Start tracking your finances by recording your first income or expense."
          ctaLabel="Add Your First Transaction"
          onCtaClick={() => setShowForm(true)}
        />
        <TransactionFormModal
          isOpen={showForm}
          onClose={() => setShowForm(false)}
          transaction={null}
          onSaved={handleSaved}
        />
      </div>
    );
  }

  return (
    <div>
      <div className="flex items-center justify-between mb-6">
        <h1 className="text-xl font-semibold text-gray-900">Transactions</h1>
        <Button variant="primary" onClick={() => setShowForm(true)}>
          <Plus className="h-4 w-4" />
          Add Transaction
        </Button>
      </div>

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
              />
            ))}
          </div>
        ))}
      </div>

      {hasMore && (
        <div ref={sentinelRef} className="py-4">
          {isLoadingMore && (
            <div className="space-y-4">
              {[...Array(3)].map((_, i) => (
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
          )}
        </div>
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
    </div>
  );
}