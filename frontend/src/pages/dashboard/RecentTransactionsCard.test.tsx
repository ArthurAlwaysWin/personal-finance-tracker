import { render, screen } from '@testing-library/react';
import { describe, it, expect } from 'vitest';
import { MemoryRouter } from 'react-router-dom';
import { RecentTransactionsCard } from './RecentTransactionsCard';
import type { TransactionResponse } from '../../types/transaction';

const mockTransactions: TransactionResponse[] = [
  {
    id: 1,
    type: 'EXPENSE',
    amount: 50,
    categoryId: 1,
    categoryName: 'Food',
    accountId: 1,
    accountName: 'Bank',
    date: '2026-05-10',
    notes: null,
    createdAt: '',
    updatedAt: '',
  },
  {
    id: 2,
    type: 'INCOME',
    amount: 3000,
    categoryId: 2,
    categoryName: 'Salary',
    accountId: 1,
    accountName: 'Bank',
    date: '2026-05-09',
    notes: null,
    createdAt: '',
    updatedAt: '',
  },
];

describe('RecentTransactionsCard', () => {
  it('renders transaction list with category names', () => {
    render(
      <MemoryRouter>
        <RecentTransactionsCard transactions={mockTransactions} isLoading={false} />
      </MemoryRouter>
    );
    expect(screen.getByText('Recent Transactions')).toBeInTheDocument();
    expect(screen.getByText('Food')).toBeInTheDocument();
    expect(screen.getByText('Salary')).toBeInTheDocument();
  });

  it('shows empty message when no transactions', () => {
    render(
      <MemoryRouter>
        <RecentTransactionsCard transactions={[]} isLoading={false} />
      </MemoryRouter>
    );
    expect(screen.getByText('No recent transactions')).toBeInTheDocument();
  });

  it('shows skeleton when loading', () => {
    const { container } = render(
      <MemoryRouter>
        <RecentTransactionsCard transactions={[]} isLoading={true} />
      </MemoryRouter>
    );
    expect(container.querySelector('.animate-pulse')).toBeInTheDocument();
  });
});
