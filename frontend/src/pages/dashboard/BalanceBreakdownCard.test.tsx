import { render, screen } from '@testing-library/react';
import { describe, it, expect } from 'vitest';
import { BalanceBreakdownCard } from './BalanceBreakdownCard';

describe('BalanceBreakdownCard', () => {
  it('renders loading skeleton when isLoading is true', () => {
    const { container } = render(
      <BalanceBreakdownCard balancesByCurrency={{}} isLoading={true} />
    );
    expect(container.querySelector('.animate-pulse')).toBeInTheDocument();
  });

  it('renders empty state when no balances', () => {
    render(<BalanceBreakdownCard balancesByCurrency={{}} isLoading={false} />);
    expect(screen.getByText('No balances')).toBeInTheDocument();
  });

  it('renders currency breakdown when data is provided', () => {
    render(
      <BalanceBreakdownCard
        balancesByCurrency={{ AUD: '10000.00', CNY: '50000.00' }}
        isLoading={false}
      />
    );
    expect(screen.getByText('AUD')).toBeInTheDocument();
    expect(screen.getByText('CNY')).toBeInTheDocument();
  });

  it('renders title', () => {
    render(<BalanceBreakdownCard balancesByCurrency={{}} isLoading={false} />);
    expect(screen.getByText('Balance by Currency')).toBeInTheDocument();
  });
});
