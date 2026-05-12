import type { AccountResponse } from '../../types/account';
import { AmountDisplay } from '../../components/shared/AmountDisplay';
import { Skeleton } from '../../components/shared/Skeleton';

interface BalanceCardProps {
  accounts: AccountResponse[];
  isLoading: boolean;
}

export function BalanceCard({ accounts, isLoading }: BalanceCardProps) {
  const totalBalance = accounts.reduce((sum, acc) => sum + acc.initialBalance, 0);

  return (
    <div className="bg-white dark:bg-gray-800 rounded-lg shadow-sm border border-gray-200 dark:border-gray-700 p-6">
      <h2 className="text-sm font-medium text-gray-500 dark:text-gray-400">Total Balance</h2>
      {isLoading ? (
        <div className="mt-2">
          <Skeleton variant="text" className="h-8 w-32" />
          <Skeleton variant="text" className="h-4 w-20 mt-1" />
        </div>
      ) : (
        <>
          <p className="text-2xl font-semibold mt-2 text-gray-900 dark:text-gray-100">
            <AmountDisplay amount={totalBalance} />
          </p>
          <p className="text-xs text-gray-500 dark:text-gray-400 mt-1">
            {accounts.length} account{accounts.length !== 1 ? 's' : ''}
          </p>
        </>
      )}
    </div>
  );
}