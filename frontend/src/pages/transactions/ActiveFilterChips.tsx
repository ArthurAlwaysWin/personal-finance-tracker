import { X } from 'lucide-react';
import { ActiveFilter } from '../../types/transaction';

interface ActiveFilterChipsProps {
  filters: ActiveFilter[];
  onRemove: (key: string) => void;
  onClearAll: () => void;
}

export function ActiveFilterChips({ filters, onRemove, onClearAll }: ActiveFilterChipsProps) {
  if (filters.length === 0) return null;

  const getChipColor = (type: ActiveFilter['type']) => {
    switch (type) {
      case 'search': return 'bg-blue-100 text-blue-800';
      case 'category': return 'bg-green-100 text-green-800';
      case 'account': return 'bg-purple-100 text-purple-800';
      case 'amount': return 'bg-yellow-100 text-yellow-800';
      case 'date': return 'bg-orange-100 text-orange-800';
      default: return 'bg-gray-100 text-gray-800';
    }
  };

  return (
    <div className="flex flex-wrap items-center gap-2">
      <span className="text-sm text-gray-500">Active filters:</span>
      {filters.map(filter => (
        <span
          key={filter.key}
          className={`inline-flex items-center gap-1 px-2 py-1 rounded-full text-sm ${getChipColor(filter.type)}`}
        >
          <span className="font-medium">{filter.label}:</span>
          <span>{filter.value}</span>
          <button
            onClick={() => onRemove(filter.key)}
            className="hover:opacity-70"
          >
            <X className="w-3 h-3" />
          </button>
        </span>
      ))}
      <button
        onClick={onClearAll}
        className="text-sm text-gray-500 hover:text-gray-700 underline"
      >
        Clear all
      </button>
    </div>
  );
}