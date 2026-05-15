import { Link } from 'react-router-dom';
import { PiggyBank, AlertTriangle } from 'lucide-react';
import { useBudgets } from '../../hooks/useBudgets';
import { Skeleton } from '../../components/shared/Skeleton';
import type { BudgetResponse } from '../../types/budget';

export function BudgetSummaryCard() {
  const currentMonth = (() => {
    const now = new Date();
    return `${now.getFullYear()}-${String(now.getMonth() + 1).padStart(2, '0')}`;
  })();

  const { data: budgets, isLoading } = useBudgets(currentMonth);

  const totalBudgeted = budgets?.reduce((sum: number, b: BudgetResponse) => sum + b.amount, 0) || 0;
  const totalSpent = budgets?.reduce((sum: number, b: BudgetResponse) => sum + b.spent, 0) || 0;
  const overallProgress = totalBudgeted > 0 ? (totalSpent / totalBudgeted) * 100 : 0;
  const overBudgetCount =
    budgets?.filter((b: BudgetResponse) => b.progressPercentage >= 100).length || 0;

  const formatCurrency = (value: number) => {
    return new Intl.NumberFormat('zh-CN', {
      style: 'currency',
      currency: 'CNY',
      minimumFractionDigits: 2,
      maximumFractionDigits: 2,
    }).format(value);
  };

  const getProgressColor = () => {
    if (overallProgress >= 100) return 'bg-red-500';
    if (overallProgress >= 80) return 'bg-yellow-500';
    return 'bg-green-500';
  };

  return (
    <div className="bg-white dark:bg-gray-800 rounded-lg shadow-sm border border-gray-200 dark:border-gray-700 p-6">
      <div className="flex items-center justify-between mb-4">
        <h2 className="text-sm font-medium text-gray-500 dark:text-gray-400">Budget Overview</h2>
        <PiggyBank className="h-5 w-5 text-gray-400 dark:text-gray-500" />
      </div>

      {isLoading ? (
        <div>
          <Skeleton variant="text" className="h-8 w-32 mb-2" />
          <Skeleton variant="rect" className="h-2 w-full mb-2" />
          <Skeleton variant="text" className="h-4 w-full" />
        </div>
      ) : (
        <>
          <div className="mb-2">
            <span className="text-2xl font-semibold tabular-nums text-gray-900 dark:text-gray-100">
              {formatCurrency(totalSpent)}
            </span>
            <span className="text-sm text-gray-500 dark:text-gray-400">
              {' '}
              / {formatCurrency(totalBudgeted)}
            </span>
          </div>

          <div className="h-2 bg-gray-200 dark:bg-gray-700 rounded-full overflow-hidden mb-3">
            <div
              className={`h-full transition-all duration-500 ease-out ${getProgressColor()}`}
              style={{ width: `${Math.min(overallProgress, 100)}%` }}
            />
          </div>

          <div className="flex items-center justify-between text-xs text-gray-500 dark:text-gray-400 mb-4">
            <span>{overallProgress.toFixed(1)}% used</span>
            <span>{budgets?.length || 0} categories</span>
          </div>

          {overBudgetCount > 0 && (
            <div className="flex items-center gap-2 p-2 bg-red-50 dark:bg-red-900/30 rounded-md mb-4">
              <AlertTriangle className="h-4 w-4 text-red-600 dark:text-red-400 animate-pulse" />
              <span className="text-sm text-red-600 dark:text-red-400">
                {overBudgetCount} {overBudgetCount === 1 ? 'category' : 'categories'} over budget
              </span>
            </div>
          )}

          <Link
            to="/budgets"
            className="block text-center text-sm text-blue-600 dark:text-blue-400 hover:text-blue-700 dark:hover:text-blue-300 font-medium"
          >
            View All Budgets
          </Link>
        </>
      )}
    </div>
  );
}
