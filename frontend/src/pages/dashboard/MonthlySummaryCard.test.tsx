import { render, screen } from '@testing-library/react';
import { describe, it, expect } from 'vitest';
import { MonthlySummaryCard } from './MonthlySummaryCard';
import type { TransactionResponse } from '../../types/transaction';

const mockTransactions: TransactionResponse[] = [
  {
    id: 1,
    type: 'INCOME',
    amount: 5000,
    categoryId: 1,
    categoryName: 'Salary',
    accountId: 1,
    accountName: 'Bank',
    date: '2026-05-01',
    notes: null,
    createdAt: '',
    updatedAt: '',
  },
  {
    id: 2,
    type: 'EXPENSE',
    amount: 200,
    categoryId: 2,
    categoryName: 'Food',
    accountId: 1,
    accountName: 'Bank',
    date: '2026-05-02',
    notes: null,
    createdAt: '',
    updatedAt: '',
  },
];

describe('MonthlySummaryCard', () => {
  it('renders income and expense totals', () => {
    render(<MonthlySummaryCard transactions={mockTransactions} isLoading={false} />);
    expect(screen.getByText('This Month')).toBeInTheDocument();
    expect(screen.getByText('Income')).toBeInTheDocument();
    expect(screen.getByText('Expense')).toBeInTheDocument();
  });

  it('shows skeleton when loading', () => {
    const { container } = render(<MonthlySummaryCard transactions={[]} isLoading={true} />);
    expect(container.querySelector('.animate-pulse')).toBeInTheDocument();
  });
});
