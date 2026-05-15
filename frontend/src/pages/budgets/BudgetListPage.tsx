import { useState } from 'react';
import { useQueryClient } from '@tanstack/react-query';
import { Plus, ChevronLeft, ChevronRight, PiggyBank } from 'lucide-react';
import { deleteBudget } from '../../api/budgets';
import { useBudgets } from '../../hooks/useBudgets';
import { Button } from '../../components/shared/Button';
import { EmptyState } from '../../components/shared/EmptyState';
import { Skeleton } from '../../components/shared/Skeleton';
import { ConfirmDialog } from '../../components/shared/ConfirmDialog';
import { useToast } from '../../components/shared/ToastContainer';
import { BudgetCard } from './BudgetCard';
import { BudgetFormModal } from './BudgetFormModal';
import type { BudgetResponse } from '../../types/budget';

export function BudgetListPage() {
  const queryClient = useQueryClient();
  const { addToast } = useToast();

  const [currentMonth, setCurrentMonth] = useState(() => {
    const now = new Date();
    return `${now.getFullYear()}-${String(now.getMonth() + 1).padStart(2, '0')}`;
  });

  const [isFormOpen, setIsFormOpen] = useState(false);
  const [editingBudget, setEditingBudget] = useState<BudgetResponse | null>(null);
  const [deletingBudget, setDeletingBudget] = useState<BudgetResponse | null>(null);

  const { data: budgets, isLoading } = useBudgets(currentMonth);

  const navigateMonth = (direction: 'prev' | 'next') => {
    const [year, month] = currentMonth.split('-').map(Number);
    const date = new Date(year, month - 1 + (direction === 'next' ? 1 : -1), 1);
    const newMonth = `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}`;
    setCurrentMonth(newMonth);
  };

  const formatMonthDisplay = (yearMonth: string) => {
    const [year, month] = yearMonth.split('-');
    const date = new Date(Number(year), Number(month) - 1, 1);
    return date.toLocaleDateString('en-US', { month: 'long', year: 'numeric' });
  };

  const handleEdit = (budget: BudgetResponse) => {
    setEditingBudget(budget);
    setIsFormOpen(true);
  };

  const handleDelete = async () => {
    if (!deletingBudget) return;
    try {
      await deleteBudget(deletingBudget.id);
      addToast('Budget deleted successfully', 'success');
      queryClient.invalidateQueries({ queryKey: ['budgets', currentMonth] });
    } catch {
      addToast('Failed to delete budget. Please try again.', 'error');
    } finally {
      setDeletingBudget(null);
    }
  };

  const handleFormClose = () => {
    setIsFormOpen(false);
    setEditingBudget(null);
  };

  const handleFormSaved = () => {
    queryClient.invalidateQueries({ queryKey: ['budgets', currentMonth] });
  };

  return (
    <div>
      <div className="flex items-center justify-between mb-6">
        <h1 className="text-xl font-semibold text-gray-900 dark:text-gray-100">Budgets</h1>
        <Button onClick={() => setIsFormOpen(true)}>
          <Plus className="h-4 w-4" />
          Add Budget
        </Button>
      </div>

      <div className="flex items-center justify-center gap-4 mb-6">
        <button
          onClick={() => navigateMonth('prev')}
          className="p-2 text-gray-400 hover:text-gray-600 dark:hover:text-gray-200 hover:bg-gray-100 dark:hover:bg-gray-800 rounded-md transition-colors"
          aria-label="Previous month"
        >
          <ChevronLeft className="h-5 w-5" />
        </button>
        <span className="text-sm font-medium text-gray-700 dark:text-gray-300 min-w-[140px] text-center">
          {formatMonthDisplay(currentMonth)}
        </span>
        <button
          onClick={() => navigateMonth('next')}
          className="p-2 text-gray-400 hover:text-gray-600 dark:hover:text-gray-200 hover:bg-gray-100 dark:hover:bg-gray-800 rounded-md transition-colors"
          aria-label="Next month"
        >
          <ChevronRight className="h-5 w-5" />
        </button>
      </div>

      {isLoading ? (
        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-4">
          {Array.from({ length: 6 }).map((_, i) => (
            <div
              key={i}
              className="bg-white dark:bg-gray-800 rounded-lg shadow-sm border border-gray-200 dark:border-gray-700 p-4"
            >
              <Skeleton variant="text" className="h-4 w-24 mb-3" />
              <Skeleton variant="text" className="h-6 w-32 mb-2" />
              <Skeleton variant="rect" className="h-2 w-full mb-2" />
              <Skeleton variant="text" className="h-3 w-full" />
            </div>
          ))}
        </div>
      ) : budgets && budgets.length > 0 ? (
        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-4">
          {budgets.map((budget: BudgetResponse) => (
            <BudgetCard
              key={budget.id}
              budget={budget}
              onEdit={handleEdit}
              onDelete={setDeletingBudget}
            />
          ))}
        </div>
      ) : (
        <EmptyState
          icon={<PiggyBank className="h-12 w-12" />}
          heading="No budgets set"
          body="Set monthly budgets for your expense categories to track spending."
          ctaLabel="Create Your First Budget"
          onCtaClick={() => setIsFormOpen(true)}
        />
      )}

      <BudgetFormModal
        isOpen={isFormOpen}
        onClose={handleFormClose}
        budget={editingBudget}
        currentMonth={currentMonth}
        onSaved={handleFormSaved}
      />

      <ConfirmDialog
        isOpen={!!deletingBudget}
        onClose={() => setDeletingBudget(null)}
        onConfirm={handleDelete}
        title="Delete Budget"
        message={`Are you sure you want to delete the budget for ${deletingBudget?.categoryName}? This action cannot be undone.`}
        confirmLabel="Delete"
      />
    </div>
  );
}
