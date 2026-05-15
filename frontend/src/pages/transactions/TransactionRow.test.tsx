import { render, screen } from '@testing-library/react';
import { describe, expect, it, vi } from 'vitest';
import { TransactionRow } from './TransactionRow';
import type { TransactionResponse } from '../../types/transaction';

const transaction: TransactionResponse = {
  id: 1,
  type: 'EXPENSE',
  amount: 12.5,
  categoryId: 1,
  categoryName: 'Food',
  accountId: 1,
  accountName: 'Bank',
  date: '2026-05-15',
  notes: 'Coffee (large)',
  createdAt: '',
  updatedAt: '',
};

describe('TransactionRow', () => {
  it('highlights search text containing regex special characters', () => {
    render(
      <TransactionRow
        transaction={transaction}
        onEdit={vi.fn()}
        onDelete={vi.fn()}
        searchQuery="(large)"
      />
    );

    expect(screen.getByText('(large)').tagName).toBe('MARK');
    expect(screen.getByText((content) => content.includes('Coffee'))).toBeInTheDocument();
  });

  it('renders highlighted notes as text instead of html', () => {
    render(
      <TransactionRow
        transaction={{
          ...transaction,
          notes: '<img src=x onerror=alert(1)>',
          highlightedNotes: '<mark>unsafe</mark>',
        }}
        onEdit={vi.fn()}
        onDelete={vi.fn()}
      />
    );

    expect(screen.getByText('<img src=x onerror=alert(1)>')).toBeInTheDocument();
    expect(screen.queryByText('unsafe')).not.toBeInTheDocument();
  });
});
