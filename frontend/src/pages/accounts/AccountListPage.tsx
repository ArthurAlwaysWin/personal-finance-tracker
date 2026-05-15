import { useState, useEffect } from 'react';
import { Plus } from 'lucide-react';
import { listAccounts, deleteAccount } from '../../api/accounts';
import { useToast } from '../../components/shared/ToastContainer';
import { Button } from '../../components/shared/Button';
import { Skeleton } from '../../components/shared/Skeleton';
import { EmptyState } from '../../components/shared/EmptyState';
import { ConfirmDialog } from '../../components/shared/ConfirmDialog';
import { AccountCard } from './AccountCard';
import { AccountFormModal } from './AccountFormModal';
import type { AccountResponse } from '../../types/account';

export function AccountListPage() {
  const [accounts, setAccounts] = useState<AccountResponse[]>([]);
  const [isLoading, setIsLoading] = useState(true);
  const [showForm, setShowForm] = useState(false);
  const [editingAccount, setEditingAccount] = useState<AccountResponse | null>(null);
  const [deletingAccount, setDeletingAccount] = useState<AccountResponse | null>(null);

  const { addToast } = useToast();

  const fetchAccounts = async () => {
    try {
      const response = await listAccounts({ size: 100 });
      setAccounts(response.content);
    } catch (error) {
      addToast('Failed to load accounts. Please try again.', 'error');
    } finally {
      setIsLoading(false);
    }
  };

  useEffect(() => {
    fetchAccounts();
  }, []);

  const handleDelete = async () => {
    if (!deletingAccount) return;
    try {
      await deleteAccount(deletingAccount.id);
      setAccounts((prev) => prev.filter((a) => a.id !== deletingAccount.id));
      addToast('Account deleted successfully', 'success');
      setDeletingAccount(null);
    } catch (error) {
      addToast('Failed to delete account. Please try again.', 'error');
    }
  };

  const handleSaved = () => {
    setIsLoading(true);
    fetchAccounts();
  };

  if (isLoading) {
    return (
      <div>
        <div className="flex items-center justify-between mb-6">
          <h1 className="text-xl font-semibold text-gray-900 dark:text-gray-100">Accounts</h1>
          <Button variant="primary" disabled>
            <Plus className="h-4 w-4" />
            Add Account
          </Button>
        </div>
        <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-4">
          {[...Array(3)].map((_, i) => (
            <Skeleton key={i} variant="rect" className="h-40 w-full" />
          ))}
        </div>
      </div>
    );
  }

  if (accounts.length === 0) {
    return (
      <div>
        <div className="flex items-center justify-between mb-6">
          <h1 className="text-xl font-semibold text-gray-900 dark:text-gray-100">Accounts</h1>
          <Button variant="primary" onClick={() => setShowForm(true)}>
            <Plus className="h-4 w-4" />
            Add Account
          </Button>
        </div>
        <EmptyState
          heading="No accounts set up"
          body="Create a financial account to start tracking your balances."
          ctaLabel="Add Your First Account"
          onCtaClick={() => setShowForm(true)}
        />
        <AccountFormModal
          isOpen={showForm}
          onClose={() => setShowForm(false)}
          account={null}
          onSaved={handleSaved}
        />
      </div>
    );
  }

  return (
    <div>
      <div className="flex items-center justify-between mb-6">
        <h1 className="text-xl font-semibold text-gray-900 dark:text-gray-100">Accounts</h1>
        <Button variant="primary" onClick={() => setShowForm(true)}>
          <Plus className="h-4 w-4" />
          Add Account
        </Button>
      </div>

      <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-4">
        {accounts.map((account) => (
          <AccountCard
            key={account.id}
            account={account}
            onEdit={(a) => {
              setEditingAccount(a);
              setShowForm(true);
            }}
            onDelete={(a) => setDeletingAccount(a)}
          />
        ))}
      </div>

      <AccountFormModal
        isOpen={showForm}
        onClose={() => {
          setShowForm(false);
          setEditingAccount(null);
        }}
        account={editingAccount}
        onSaved={handleSaved}
      />

      <ConfirmDialog
        isOpen={!!deletingAccount}
        onClose={() => setDeletingAccount(null)}
        onConfirm={handleDelete}
        title="Delete account"
        message="All transactions in this account will be preserved but the account will be archived."
        confirmLabel="Delete"
      />
    </div>
  );
}
