import type { TransactionResponse } from '../../types/transaction';
import { AmountDisplay } from '../../components/shared/AmountDisplay';
import { Skeleton } from '../../components/shared/Skeleton';

interface TopCategoriesCardProps {
  transactions: TransactionResponse[];
  isLoading: boolean;
}

export function TopCategoriesCard({ transactions, isLoading }: TopCategoriesCardProps) {
  const categoryTotals = new Map<string, number>();
  transactions
    .filter((t) => t.type === 'EXPENSE')
    .forEach((t) => {
      categoryTotals.set(t.categoryName, (categoryTotals.get(t.categoryName) || 0) + t.amount);
    });
  const sorted = Array.from(categoryTotals.entries())
    .sort((a, b) => b[1] - a[1])
    .slice(0, 5);

  return (
    <div className="bg-white dark:bg-gray-800 rounded-lg shadow-sm border border-gray-200 dark:border-gray-700 p-6">
      <h2 className="text-sm font-medium text-gray-500 dark:text-gray-400 mb-4">Top Spending</h2>
      {isLoading ? (
        <div className="space-y-2">
          <Skeleton variant="rect" className="h-10 w-full" />
          <Skeleton variant="rect" className="h-10 w-full" />
          <Skeleton variant="rect" className="h-10 w-full" />
        </div>
      ) : sorted.length === 0 ? (
        <p className="text-sm text-gray-500 dark:text-gray-400 text-center py-8">
          No expenses this month
        </p>
      ) : (
        <div>
          {sorted.map(([name, total], index) => (
            <div key={name} className="flex items-center justify-between py-2">
              <div className="flex items-center gap-3">
                <span className="text-xs text-gray-400 dark:text-gray-500 w-4">{index + 1}</span>
                <span className="text-sm text-gray-900 dark:text-gray-100">{name}</span>
              </div>
              <AmountDisplay amount={total} type="EXPENSE" />
            </div>
          ))}
        </div>
      )}
    </div>
  );
}
