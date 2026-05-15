import { render, screen } from '@testing-library/react';
import { describe, it, expect } from 'vitest';
import { BalanceCard } from './BalanceCard';

describe('BalanceCard', () => {
  it('renders total balance from dashboard API', () => {
    render(<BalanceCard totalBalanceAUD="15000.00" accountCount={3} isLoading={false} />);
    expect(screen.getByText('Total Balance (AUD)')).toBeInTheDocument();
  });

  it('shows account count', () => {
    render(<BalanceCard totalBalanceAUD="15000.00" accountCount={3} isLoading={false} />);
    expect(screen.getByText('3 accounts')).toBeInTheDocument();
  });

  it('shows skeleton when loading', () => {
    const { container } = render(
      <BalanceCard totalBalanceAUD="0" accountCount={0} isLoading={true} />
    );
    expect(container.querySelector('.animate-pulse')).toBeInTheDocument();
  });
});
