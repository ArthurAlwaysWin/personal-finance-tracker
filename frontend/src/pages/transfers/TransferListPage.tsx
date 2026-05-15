import { useState, useEffect } from 'react';
import { Plus, ArrowRightLeft } from 'lucide-react';
import { listTransfers } from '../../api/transfers';
import { listAccounts } from '../../api/accounts';
import { useToast } from '../../components/shared/ToastContainer';
import { Button } from '../../components/shared/Button';
import { Skeleton } from '../../components/shared/Skeleton';
import { EmptyState } from '../../components/shared/EmptyState';
import { Select } from '../../components/shared/Select';
import { TransferFormModal } from './TransferFormModal';
import { TransferPairDetailModal } from './TransferPairDetailModal';
import type { TransferResponse } from '../../types/transfer';
import type { AccountResponse } from '../../types/account';

export function TransferListPage() {
  const [transfers, setTransfers] = useState<TransferResponse[]>([]);
  const [accounts, setAccounts] = useState<AccountResponse[]>([]);
  const [isLoading, setIsLoading] = useState(true);
  const [showForm, setShowForm] = useState(false);
  const [accountFilter, setAccountFilter] = useState<string>('');
  const [selectedTransferId, setSelectedTransferId] = useState<number | null>(null);
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);

  const { addToast } = useToast();

  const fetchTransfers = async () => {
    try {
      const params: { accountId?: number; page: number; size: number } = { page, size: 20 };
      if (accountFilter) params.accountId = Number(accountFilter);
      const res = await listTransfers(params);
      setTransfers(res.content);
      setTotalPages(res.totalPages);
    } catch (error) {
      addToast('Failed to load transfers. Please try again.', 'error');
    } finally {
      setIsLoading(false);
    }
  };

  useEffect(() => {
    listAccounts({ size: 100 }).then((res) => setAccounts(res.content));
  }, []);

  useEffect(() => {
    setIsLoading(true);
    fetchTransfers();
  }, [page, accountFilter]);

  const handleSaved = () => {
    setIsLoading(true);
    setPage(0);
    fetchTransfers();
  };

  const accountOptions = accounts.map((a) => ({ value: String(a.id), label: a.name }));

  if (isLoading) {
    return (
      <div>
        <div className="flex items-center justify-between mb-6">
          <h1 className="text-xl font-semibold text-gray-900 dark:text-gray-100">Transfers</h1>
          <Button variant="primary" disabled>
            <Plus className="h-4 w-4" />
            New Transfer
          </Button>
        </div>
        <div className="mb-4 w-64">
          <Skeleton variant="rect" className="h-10 w-full" />
        </div>
        <div className="space-y-2">
          {[...Array(5)].map((_, i) => (
            <Skeleton key={i} variant="rect" className="h-12 w-full" />
          ))}
        </div>
      </div>
    );
  }

  return (
    <div>
      <div className="flex items-center justify-between mb-6">
        <h1 className="text-xl font-semibold text-gray-900 dark:text-gray-100">Transfers</h1>
        <Button variant="primary" onClick={() => setShowForm(true)}>
          <Plus className="h-4 w-4" />
          New Transfer
        </Button>
      </div>

      <div className="mb-4 w-64">
        <Select
          label="Filter by Account"
          id="accountFilter"
          options={accountOptions}
          placeholder="All accounts"
          value={accountFilter}
          onChange={(e) => {
            setAccountFilter(e.target.value);
            setPage(0);
          }}
        />
      </div>

      {transfers.length === 0 ? (
        <EmptyState
          heading="No transfers"
          body="Create your first transfer between accounts."
          ctaLabel="New Transfer"
          onCtaClick={() => setShowForm(true)}
        />
      ) : (
        <>
          <div className="bg-white dark:bg-gray-800 rounded-lg shadow overflow-hidden">
            <table className="min-w-full divide-y divide-gray-200 dark:divide-gray-700">
              <thead className="bg-gray-50 dark:bg-gray-700">
                <tr>
                  <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 dark:text-gray-300 uppercase tracking-wider">
                    Date
                  </th>
                  <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 dark:text-gray-300 uppercase tracking-wider">
                    From
                  </th>
                  <th className="px-6 py-3 text-center text-xs font-medium text-gray-500 dark:text-gray-300 uppercase tracking-wider"></th>
                  <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 dark:text-gray-300 uppercase tracking-wider">
                    To
                  </th>
                  <th className="px-6 py-3 text-right text-xs font-medium text-gray-500 dark:text-gray-300 uppercase tracking-wider">
                    Amount
                  </th>
                  <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 dark:text-gray-300 uppercase tracking-wider">
                    Description
                  </th>
                </tr>
              </thead>
              <tbody className="divide-y divide-gray-200 dark:divide-gray-700">
                {transfers.map((t) => (
                  <tr
                    key={t.id}
                    className="hover:bg-gray-50 dark:hover:bg-gray-700/50 cursor-pointer transition-colors"
                    onClick={() => setSelectedTransferId(t.id)}
                  >
                    <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-900 dark:text-gray-100">
                      {new Date(t.transferDate).toLocaleDateString()}
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-900 dark:text-gray-100">
                      {t.sourceAccountName}
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap text-center text-sm text-gray-400">
                      <ArrowRightLeft className="h-4 w-4 inline" />
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-900 dark:text-gray-100">
                      {t.destinationAccountName}
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap text-sm text-right font-medium text-gray-900 dark:text-gray-100">
                      ${t.amount.toFixed(2)}
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-500 dark:text-gray-400">
                      {t.description || '—'}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>

          {totalPages > 1 && (
            <div className="flex justify-center gap-2 mt-4">
              <Button
                variant="secondary"
                disabled={page === 0}
                onClick={() => setPage((p) => p - 1)}
              >
                Previous
              </Button>
              <span className="py-2 px-4 text-sm text-gray-600 dark:text-gray-400">
                Page {page + 1} of {totalPages}
              </span>
              <Button
                variant="secondary"
                disabled={page >= totalPages - 1}
                onClick={() => setPage((p) => p + 1)}
              >
                Next
              </Button>
            </div>
          )}
        </>
      )}

      <TransferFormModal
        isOpen={showForm}
        onClose={() => setShowForm(false)}
        onSaved={handleSaved}
      />

      <TransferPairDetailModal
        transferId={selectedTransferId}
        isOpen={selectedTransferId !== null}
        onClose={() => setSelectedTransferId(null)}
      />
    </div>
  );
}
