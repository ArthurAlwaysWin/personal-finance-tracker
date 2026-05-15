import { AmountDisplay } from '../../components/shared/AmountDisplay';
import { Skeleton } from '../../components/shared/Skeleton';

interface BalanceCardProps {
  totalBalanceAUD: string;
  accountCount: number;
  isLoading: boolean;
}

export function BalanceCard({ totalBalanceAUD, accountCount, isLoading }: BalanceCardProps) {
  return (
    <div className="bg-white dark:bg-gray-800 rounded-lg shadow-sm border border-gray-200 dark:border-gray-700 p-6">
      <h2 className="text-sm font-medium text-gray-500 dark:text-gray-400">Total Balance (AUD)</h2>
      {isLoading ? (
        <div className="mt-2">
          <Skeleton variant="text" className="h-8 w-32" />
          <Skeleton variant="text" className="h-4 w-20 mt-1" />
        </div>
      ) : (
        <>
          <p className="text-2xl font-semibold mt-2 text-gray-900 dark:text-gray-100">
            <AmountDisplay amount={parseFloat(totalBalanceAUD)} currency="AUD" />
          </p>
          <p className="text-xs text-gray-500 dark:text-gray-400 mt-1">
            {accountCount} account{accountCount !== 1 ? 's' : ''}
          </p>
        </>
      )}
    </div>
  );
}
