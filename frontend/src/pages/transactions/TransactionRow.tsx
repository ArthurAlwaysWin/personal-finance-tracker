import { Trash2 } from 'lucide-react';
import { AmountDisplay } from '../../components/shared/AmountDisplay';
import type { TransactionResponse } from '../../types/transaction';

interface TransactionRowProps {
  transaction: TransactionResponse;
  onEdit: (t: TransactionResponse) => void;
  onDelete: (t: TransactionResponse) => void;
  searchQuery?: string;
}

export function TransactionRow({ transaction, onEdit, onDelete, searchQuery }: TransactionRowProps) {
  const renderHighlightedText = (text: string, highlighted?: string) => {
    if (highlighted) {
      return <span dangerouslySetInnerHTML={{ __html: highlighted }} />;
    }
    if (searchQuery) {
      const regex = new RegExp(`(${searchQuery})`, 'gi');
      const parts = text.split(regex);
      return (
        <span>
          {parts.map((part, i) =>
            regex.test(part) ? (
              <mark key={i} className="bg-yellow-200">{part}</mark>
            ) : (
              part
            )
          )}
        </span>
      );
    }
    return <span>{text}</span>;
  };

  return (
    <div
      className="flex items-center py-3 px-1 hover:bg-gray-50 rounded-md cursor-pointer"
      onClick={() => onEdit(transaction)}
    >
      <div className="w-8 h-8 rounded-full bg-gray-100 flex items-center justify-center shrink-0">
        <span className="text-xs text-gray-500">
          {transaction.categoryName.charAt(0)}
        </span>
      </div>
      <div className="flex-1 ml-3 min-w-0">
        <p className="text-sm text-gray-900 truncate">
          {renderHighlightedText(transaction.notes || transaction.categoryName, transaction.highlightedNotes)}
        </p>
        <p className="text-xs text-gray-500">
          {transaction.categoryName} &middot; {transaction.accountName}
        </p>
      </div>
      <div className="flex items-center gap-2 ml-2 shrink-0">
        <AmountDisplay amount={transaction.amount} type={transaction.type} />
        <button
          onClick={(e) => {
            e.stopPropagation();
            onDelete(transaction);
          }}
          className="p-1 text-gray-400 hover:text-red-600"
          aria-label="Delete transaction"
        >
          <Trash2 className="h-4 w-4" />
        </button>
      </div>
    </div>
  );
}