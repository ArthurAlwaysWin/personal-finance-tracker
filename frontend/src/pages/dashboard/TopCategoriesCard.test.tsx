import { render, screen } from '@testing-library/react';
import { describe, it, expect } from 'vitest';
import { TopCategoriesCard } from './TopCategoriesCard';
import type { TransactionResponse } from '../../types/transaction';

const mockTransactions: TransactionResponse[] = [
  {
    id: 1,
    type: 'EXPENSE',
    amount: 300,
    categoryId: 1,
    categoryName: 'Food',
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
    categoryName: 'Transport',
    accountId: 1,
    accountName: 'Bank',
    date: '2026-05-02',
    notes: null,
    createdAt: '',
    updatedAt: '',
  },
  {
    id: 3,
    type: 'EXPENSE',
    amount: 100,
    categoryId: 1,
    categoryName: 'Food',
    accountId: 1,
    accountName: 'Bank',
    date: '2026-05-03',
    notes: null,
    createdAt: '',
    updatedAt: '',
  },
  {
    id: 4,
    type: 'INCOME',
    amount: 5000,
    categoryId: 3,
    categoryName: 'Salary',
    accountId: 1,
    accountName: 'Bank',
    date: '2026-05-01',
    notes: null,
    createdAt: '',
    updatedAt: '',
  },
];

describe('TopCategoriesCard', () => {
  it('renders top expense categories ranked by total', () => {
    render(<TopCategoriesCard transactions={mockTransactions} isLoading={false} />);
    expect(screen.getByText('Top Spending')).toBeInTheDocument();
    expect(screen.getByText('Food')).toBeInTheDocument();
    expect(screen.getByText('Transport')).toBeInTheDocument();
    expect(screen.queryByText('Salary')).not.toBeInTheDocument();
  });

  it('shows empty message when no expense transactions', () => {
    const incomeOnly: TransactionResponse[] = [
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
    ];
    render(<TopCategoriesCard transactions={incomeOnly} isLoading={false} />);
    expect(screen.getByText('No expenses this month')).toBeInTheDocument();
  });

  it('shows skeleton when loading', () => {
    const { container } = render(<TopCategoriesCard transactions={[]} isLoading={true} />);
    expect(container.querySelector('.animate-pulse')).toBeInTheDocument();
  });
});
