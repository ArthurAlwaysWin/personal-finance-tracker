import { render, screen } from '@testing-library/react';
import { describe, it, expect } from 'vitest';
import { BalanceCard } from './BalanceCard';
import type { AccountResponse } from '../../types/account';

const mockAccounts: AccountResponse[] = [
  { id: 1, name: 'Bank', accountType: 'BANK_CARD', initialBalance: 1000, currency: 'CNY', deleted: false, createdAt: '', updatedAt: '' },
  { id: 2, name: 'Cash', accountType: 'CASH', initialBalance: 500, currency: 'CNY', deleted: false, createdAt: '', updatedAt: '' },
];

describe('BalanceCard', () => {
  it('renders total balance from accounts', () => {
    render(<BalanceCard accounts={mockAccounts} isLoading={false} />);
    expect(screen.getByText('Total Balance')).toBeInTheDocument();
  });

  it('shows account count', () => {
    render(<BalanceCard accounts={mockAccounts} isLoading={false} />);
    expect(screen.getByText('2 accounts')).toBeInTheDocument();
  });

  it('shows skeleton when loading', () => {
    const { container } = render(<BalanceCard accounts={[]} isLoading={true} />);
    expect(container.querySelector('.animate-pulse')).toBeInTheDocument();
  });
});