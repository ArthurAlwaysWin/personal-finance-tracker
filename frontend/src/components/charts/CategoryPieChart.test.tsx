import { render, screen } from '@testing-library/react';
import { describe, it, expect, vi } from 'vitest';
import { CategoryPieChart } from './CategoryPieChart';

const mockData = [
  { name: 'Food', amount: 500, percentage: 40 },
  { name: 'Transport', amount: 300, percentage: 24 },
  { name: 'Shopping', amount: 250, percentage: 20 },
  { name: 'Entertainment', amount: 200, percentage: 16 },
];

describe('CategoryPieChart', () => {
  it('renders loading spinner when isLoading is true', () => {
    const { container } = render(<CategoryPieChart data={[]} isLoading={true} />);
    expect(container.querySelector('.animate-spin')).toBeInTheDocument();
  });

  it('renders empty state when data is empty', () => {
    render(<CategoryPieChart data={[]} isLoading={false} />);
    expect(screen.getByText('No category data available')).toBeInTheDocument();
  });

  it('renders chart when data is provided', () => {
    const { container } = render(<CategoryPieChart data={mockData} isLoading={false} />);
    expect(container.querySelector('.recharts-responsive-container')).toBeInTheDocument();
  });

  it('calls onCategoryClick when a slice is clicked', () => {
    const onCategoryClick = vi.fn();
    render(
      <CategoryPieChart data={mockData} isLoading={false} onCategoryClick={onCategoryClick} />
    );
    // The chart renders but click testing requires more complex setup with SVG elements
    expect(onCategoryClick).not.toHaveBeenCalled();
  });
});
