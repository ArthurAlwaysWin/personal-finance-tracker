import { AlertTriangle, Pencil, Trash2 } from 'lucide-react';
import type { BudgetResponse } from '../../types/budget';

interface BudgetCardProps {
  budget: BudgetResponse;
  onEdit: (budget: BudgetResponse) => void;
  onDelete: (budget: BudgetResponse) => void;
}

export function BudgetCard({ budget, onEdit, onDelete }: BudgetCardProps) {
  const { categoryName, amount, spent, remaining, progressPercentage } = budget;

  const getProgressColor = () => {
    if (progressPercentage >= 100) return 'bg-red-500';
    if (progressPercentage >= 80) return 'bg-yellow-500';
    return 'bg-green-500';
  };

  const getWarningIcon = () => {
    if (progressPercentage >= 100) {
      return (
        <AlertTriangle className="h-4 w-4 text-red-600 animate-pulse" aria-label="Over budget" />
      );
    }
    if (progressPercentage >= 80) {
      return (
        <AlertTriangle
          className="h-4 w-4 text-yellow-500 animate-pulse"
          aria-label="Approaching budget limit"
        />
      );
    }
    return null;
  };

  const formatCurrency = (value: number) => {
    return new Intl.NumberFormat('zh-CN', {
      style: 'currency',
      currency: 'CNY',
      minimumFractionDigits: 2,
      maximumFractionDigits: 2,
    }).format(value);
  };

  return (
    <div className="bg-white rounded-lg shadow-sm border border-gray-200 p-4 hover:shadow-md transition-shadow">
      <div className="flex items-center justify-between mb-3">
        <span className="text-sm font-medium text-gray-900">{categoryName}</span>
        {getWarningIcon()}
      </div>

      <div className="mb-2">
        <span className="text-lg font-semibold tabular-nums">{formatCurrency(spent)}</span>
        <span className="text-sm text-gray-500"> / {formatCurrency(amount)}</span>
      </div>

      <div className="h-2 bg-gray-200 rounded-full overflow-hidden mb-2">
        <div
          className={`h-full transition-all duration-500 ease-out ${getProgressColor()}`}
          style={{ width: `${Math.min(progressPercentage, 100)}%` }}
        />
      </div>

      <div className="flex items-center justify-between text-xs text-gray-500">
        <span>{progressPercentage.toFixed(1)}% used</span>
        <span>
          {remaining >= 0
            ? `${formatCurrency(remaining)} remaining`
            : `${formatCurrency(Math.abs(remaining))} over budget`}
        </span>
      </div>

      <div className="flex justify-end gap-2 mt-3 pt-3 border-t border-gray-100">
        <button
          onClick={() => onEdit(budget)}
          className="p-1.5 text-gray-400 hover:text-blue-600"
          aria-label="Edit budget"
        >
          <Pencil size={16} />
        </button>
        <button
          onClick={() => onDelete(budget)}
          className="p-1.5 text-gray-400 hover:text-red-600"
          aria-label="Delete budget"
        >
          <Trash2 size={16} />
        </button>
      </div>
    </div>
  );
}
