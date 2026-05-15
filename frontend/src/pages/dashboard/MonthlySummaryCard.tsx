import type { TransactionResponse } from '../../types/transaction';
import { AmountDisplay } from '../../components/shared/AmountDisplay';
import { Skeleton } from '../../components/shared/Skeleton';

interface MonthlySummaryCardProps {
  transactions: TransactionResponse[];
  isLoading: boolean;
}

export function MonthlySummaryCard({ transactions, isLoading }: MonthlySummaryCardProps) {
  const income = transactions
    .filter((t) => t.type === 'INCOME')
    .reduce((sum, t) => sum + t.amount, 0);
  const expense = transactions
    .filter((t) => t.type === 'EXPENSE')
    .reduce((sum, t) => sum + t.amount, 0);
  const net = income - expense;

  return (
    <div className="bg-white dark:bg-gray-800 rounded-lg shadow-sm border border-gray-200 dark:border-gray-700 p-6">
      <h2 className="text-sm font-medium text-gray-500 dark:text-gray-400">This Month</h2>
      {isLoading ? (
        <div className="mt-2">
          <Skeleton variant="text" className="h-6 w-24" />
          <Skeleton variant="text" className="h-6 w-24 mt-1" />
          <Skeleton variant="text" className="h-6 w-20 mt-3" />
        </div>
      ) : (
        <>
          <div className="flex justify-between mt-2">
            <div>
              <span className="text-xs text-gray-500 dark:text-gray-400">Income</span>
              <p className="text-lg font-semibold">
                <AmountDisplay amount={income} type="INCOME" />
              </p>
            </div>
            <div className="text-right">
              <span className="text-xs text-gray-500 dark:text-gray-400">Expense</span>
              <p className="text-lg font-semibold">
                <AmountDisplay amount={expense} type="EXPENSE" />
              </p>
            </div>
          </div>
          <div className="border-t border-gray-100 dark:border-gray-700 mt-3 pt-3 flex justify-between">
            <span className="text-xs text-gray-500 dark:text-gray-400">Net</span>
            <p className="text-sm font-medium">
              <AmountDisplay amount={net} />
            </p>
          </div>
        </>
      )}
    </div>
  );
}
