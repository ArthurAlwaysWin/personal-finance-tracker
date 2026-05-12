import type { TransactionType } from '../../types/transaction';

interface AmountDisplayProps {
  amount: number;
  type?: TransactionType;
  currency?: string;
}

export function AmountDisplay({
  amount,
  type,
  currency = 'CNY',
}: AmountDisplayProps) {
  const formatted = new Intl.NumberFormat('zh-CN', {
    style: 'currency',
    currency,
    minimumFractionDigits: 2,
    maximumFractionDigits: 2,
  }).format(Math.abs(amount));

  let colorClass: string;
  if (type === 'INCOME') {
    colorClass = 'text-green-600 dark:text-green-400';
  } else if (type === 'EXPENSE') {
    colorClass = 'text-red-600 dark:text-red-400';
  } else if (amount > 0) {
    colorClass = 'text-green-600 dark:text-green-400';
  } else if (amount < 0) {
    colorClass = 'text-red-600 dark:text-red-400';
  } else {
    colorClass = 'text-gray-900 dark:text-gray-100';
  }

  return <span className={`tabular-nums ${colorClass}`}>{formatted}</span>;
}
