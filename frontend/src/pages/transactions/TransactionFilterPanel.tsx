import { useState } from 'react';
import { Filter, X } from 'lucide-react';
import type { TransactionSearchRequest } from '../../types/transaction';

interface TransactionFilterPanelProps {
  filters: TransactionSearchRequest;
  onFilterChange: (key: keyof TransactionSearchRequest, value: string | number | undefined) => void;
  categories: Array<{ id: number; name: string }>;
  accounts: Array<{ id: number; name: string }>;
}

export function TransactionFilterPanel({
  filters,
  onFilterChange,
  categories,
  accounts,
}: TransactionFilterPanelProps) {
  const [isOpen, setIsOpen] = useState(false);

  return (
    <div className="relative">
      <button
        onClick={() => setIsOpen(!isOpen)}
        className="flex items-center gap-2 px-4 py-2 border border-gray-300 dark:border-gray-600 rounded-lg hover:bg-gray-50 dark:hover:bg-gray-700"
      >
        <Filter className="w-4 h-4" />
        <span>Filters</span>
        {Object.keys(filters).length > 0 && (
          <span className="bg-blue-500 text-white text-xs rounded-full w-5 h-5 flex items-center justify-center">
            {Object.keys(filters).length}
          </span>
        )}
      </button>

      {isOpen && (
        <div className="absolute top-full left-0 mt-2 w-80 bg-white dark:bg-gray-800 border border-gray-200 dark:border-gray-700 rounded-lg shadow-lg z-10 p-4">
          <div className="flex justify-between items-center mb-4">
            <h3 className="font-semibold">Filters</h3>
            <button onClick={() => setIsOpen(false)}>
              <X className="w-4 h-4" />
            </button>
          </div>

          {/* Category Filter */}
          <div className="mb-4">
            <label className="block text-sm font-medium mb-1 dark:text-gray-300">Category</label>
            <select
              value={filters.categoryId ?? ''}
              onChange={(e) =>
                onFilterChange('categoryId', e.target.value ? Number(e.target.value) : undefined)
              }
              className="w-full p-2 border border-gray-300 dark:border-gray-600 rounded bg-white dark:bg-gray-700 text-gray-900 dark:text-gray-100"
            >
              <option value="">All Categories</option>
              {categories.map((cat) => (
                <option key={cat.id} value={cat.id}>
                  {cat.name}
                </option>
              ))}
            </select>
          </div>

          {/* Account Filter */}
          <div className="mb-4">
            <label className="block text-sm font-medium mb-1 dark:text-gray-300">Account</label>
            <select
              value={filters.accountId ?? ''}
              onChange={(e) =>
                onFilterChange('accountId', e.target.value ? Number(e.target.value) : undefined)
              }
              className="w-full p-2 border border-gray-300 dark:border-gray-600 rounded bg-white dark:bg-gray-700 text-gray-900 dark:text-gray-100"
            >
              <option value="">All Accounts</option>
              {accounts.map((acc) => (
                <option key={acc.id} value={acc.id}>
                  {acc.name}
                </option>
              ))}
            </select>
          </div>

          {/* Amount Range Filter */}
          <div className="mb-4">
            <label className="block text-sm font-medium mb-1 dark:text-gray-300">
              Amount Range
            </label>
            <div className="flex gap-2">
              <input
                type="number"
                placeholder="Min"
                value={filters.minAmount ?? ''}
                onChange={(e) =>
                  onFilterChange('minAmount', e.target.value ? Number(e.target.value) : undefined)
                }
                className="w-1/2 p-2 border border-gray-300 dark:border-gray-600 rounded bg-white dark:bg-gray-700 text-gray-900 dark:text-gray-100"
              />
              <input
                type="number"
                placeholder="Max"
                value={filters.maxAmount ?? ''}
                onChange={(e) =>
                  onFilterChange('maxAmount', e.target.value ? Number(e.target.value) : undefined)
                }
                className="w-1/2 p-2 border border-gray-300 dark:border-gray-600 rounded bg-white dark:bg-gray-700 text-gray-900 dark:text-gray-100"
              />
            </div>
          </div>

          {/* Date Range Filter */}
          <div className="mb-4">
            <label className="block text-sm font-medium mb-1 dark:text-gray-300">Date Range</label>
            <div className="flex gap-2">
              <input
                type="date"
                value={filters.startDate ?? ''}
                onChange={(e) => onFilterChange('startDate', e.target.value || undefined)}
                className="w-1/2 p-2 border border-gray-300 dark:border-gray-600 rounded bg-white dark:bg-gray-700 text-gray-900 dark:text-gray-100"
              />
              <input
                type="date"
                value={filters.endDate ?? ''}
                onChange={(e) => onFilterChange('endDate', e.target.value || undefined)}
                className="w-1/2 p-2 border border-gray-300 dark:border-gray-600 rounded bg-white dark:bg-gray-700 text-gray-900 dark:text-gray-100"
              />
            </div>
          </div>
        </div>
      )}
    </div>
  );
}
