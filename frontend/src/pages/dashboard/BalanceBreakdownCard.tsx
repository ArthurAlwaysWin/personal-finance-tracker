import { Skeleton } from '../../components/shared/Skeleton';

interface BalanceBreakdownCardProps {
  balancesByCurrency: Record<string, string>;
  isLoading: boolean;
}

export function BalanceBreakdownCard({ balancesByCurrency, isLoading }: BalanceBreakdownCardProps) {
  const entries = Object.entries(balancesByCurrency);

  return (
    <div className="bg-white dark:bg-gray-800 rounded-lg shadow-sm border border-gray-200 dark:border-gray-700 p-6">
      <h2 className="text-sm font-medium text-gray-500 dark:text-gray-400">Balance by Currency</h2>
      {isLoading ? (
        <div className="mt-2 space-y-2">
          {[...Array(3)].map((_, i) => (
            <Skeleton key={i} variant="text" className="h-5 w-24" />
          ))}
        </div>
      ) : entries.length === 0 ? (
        <p className="text-sm text-gray-500 dark:text-gray-400 mt-2">No balances</p>
      ) : (
        <div className="mt-3 space-y-2">
          {entries.map(([currency, amount]) => (
            <div key={currency} className="flex items-center justify-between">
              <span className="text-sm font-medium text-gray-700 dark:text-gray-300">
                {currency}
              </span>
              <span className="text-sm tabular-nums text-gray-900 dark:text-gray-100">
                {new Intl.NumberFormat('en-AU', {
                  style: 'currency',
                  currency,
                  minimumFractionDigits: 2,
                  maximumFractionDigits: 2,
                }).format(parseFloat(amount))}
              </span>
            </div>
          ))}
        </div>
      )}
    </div>
  );
}
