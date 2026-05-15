import { Link } from 'react-router-dom';
import type { TransactionResponse } from '../../types/transaction';
import { AmountDisplay } from '../../components/shared/AmountDisplay';
import { Skeleton } from '../../components/shared/Skeleton';

interface RecentTransactionsCardProps {
  transactions: TransactionResponse[];
  isLoading: boolean;
}

export function RecentTransactionsCard({ transactions, isLoading }: RecentTransactionsCardProps) {
  return (
    <div className="bg-white dark:bg-gray-800 rounded-lg shadow-sm border border-gray-200 dark:border-gray-700 p-6">
      <h2 className="text-sm font-medium text-gray-500 dark:text-gray-400 mb-4">
        Recent Transactions
      </h2>
      {isLoading ? (
        <div className="space-y-2">
          <Skeleton variant="rect" className="h-14 w-full" />
          <Skeleton variant="rect" className="h-14 w-full" />
          <Skeleton variant="rect" className="h-14 w-full" />
        </div>
      ) : transactions.length === 0 ? (
        <p className="text-sm text-gray-500 dark:text-gray-400 text-center py-8">
          No recent transactions
        </p>
      ) : (
        <>
          {transactions.slice(0, 10).map((t) => (
            <div
              key={t.id}
              className="flex items-center py-3 border-b border-gray-100 dark:border-gray-700 last:border-b-0"
            >
              <div className="w-8 h-8 rounded-full bg-gray-100 dark:bg-gray-700 flex items-center justify-center text-gray-500 dark:text-gray-400">
                {t.categoryName.charAt(0)}
              </div>
              <div className="flex-1 ml-3">
                <p className="text-sm text-gray-900 dark:text-gray-100">{t.categoryName}</p>
                <p className="text-xs text-gray-500 dark:text-gray-400">
                  {new Date(t.date).toLocaleDateString('en-AU', { month: 'short', day: 'numeric' })}{' '}
                  &middot; {t.accountName}
                </p>
              </div>
              <AmountDisplay amount={t.amount} type={t.type} />
            </div>
          ))}
          <Link
            to="/transactions"
            className="text-sm text-blue-600 dark:text-blue-400 hover:text-blue-700 dark:hover:text-blue-300 mt-3 block text-center"
          >
            View all transactions
          </Link>
        </>
      )}
    </div>
  );
}
