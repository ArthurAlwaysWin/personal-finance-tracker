import { render, screen } from '@testing-library/react';
import { describe, it, expect } from 'vitest';
import { MonthlyBarChart } from './MonthlyBarChart';

const mockData = [
  { month: '2026-01', income: 5000, expense: 3000 },
  { month: '2026-02', income: 5500, expense: 3200 },
  { month: '2026-03', income: 4800, expense: 2800 },
];

describe('MonthlyBarChart', () => {
  it('renders loading spinner when isLoading is true', () => {
    const { container } = render(<MonthlyBarChart data={[]} isLoading={true} />);
    expect(container.querySelector('.animate-spin')).toBeInTheDocument();
  });

  it('renders empty state when data is empty', () => {
    render(<MonthlyBarChart data={[]} isLoading={false} />);
    expect(screen.getByText('No monthly data available')).toBeInTheDocument();
  });

  it('renders chart when data is provided', () => {
    const { container } = render(<MonthlyBarChart data={mockData} isLoading={false} />);
    expect(container.querySelector('.recharts-responsive-container')).toBeInTheDocument();
  });
});
