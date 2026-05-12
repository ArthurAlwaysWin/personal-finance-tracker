import { Pencil, Trash2 } from 'lucide-react';
import { AmountDisplay } from '../../components/shared/AmountDisplay';
import type { AccountResponse, AccountType } from '../../types/account';

const typeLabels: Record<AccountType, string> = {
  BANK_CARD: 'Bank Card',
  ALIPAY: 'Alipay',
  WECHAT: 'WeChat',
  CASH: 'Cash',
  OTHER: 'Other',
};

interface AccountCardProps {
  account: AccountResponse;
  onEdit: (account: AccountResponse) => void;
  onDelete: (account: AccountResponse) => void;
}

export function AccountCard({ account, onEdit, onDelete }: AccountCardProps) {
  return (
    <div className="bg-white rounded-lg shadow-sm border border-gray-200 p-4 hover:shadow-md transition-shadow">
      <div className="flex items-center justify-between mb-3">
        <span className="text-sm font-medium text-gray-900">{account.name}</span>
        <span className="text-xs bg-gray-100 text-gray-600 px-2 py-0.5 rounded-full">
          {typeLabels[account.accountType]}
        </span>
      </div>

      <div className="mb-1">
        <AmountDisplay amount={account.initialBalance} currency={account.currency} />
      </div>
      <span className="text-xs text-gray-500">{account.currency}</span>

      <div className="flex justify-end gap-2 mt-3 pt-3 border-t border-gray-100">
        <button
          onClick={() => onEdit(account)}
          className="p-1.5 text-gray-400 hover:text-blue-600"
          aria-label="Edit account"
        >
          <Pencil size={16} />
        </button>
        <button
          onClick={() => onDelete(account)}
          className="p-1.5 text-gray-400 hover:text-red-600"
          aria-label="Delete account"
        >
          <Trash2 size={16} />
        </button>
      </div>
    </div>
  );
}
