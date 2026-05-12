import { useEffect, useState } from 'react';
import { useForm } from 'react-hook-form';
import axios from 'axios';
import { Modal } from '../../components/shared/Modal';
import { Input } from '../../components/shared/Input';
import { Select } from '../../components/shared/Select';
import { Button } from '../../components/shared/Button';
import { useToast } from '../../components/shared/ToastContainer';
import { createBudget, updateBudget } from '../../api/budgets';
import { listCategories } from '../../api/categories';
import type { BudgetResponse, CreateBudgetRequest } from '../../types/budget';
import type { CategoryResponse } from '../../types/category';

interface BudgetFormModalProps {
  isOpen: boolean;
  onClose: () => void;
  budget: BudgetResponse | null;
  currentMonth: string;
  onSaved: () => void;
}

export function BudgetFormModal({
  isOpen,
  onClose,
  budget,
  currentMonth,
  onSaved,
}: BudgetFormModalProps) {
  const [categories, setCategories] = useState<CategoryResponse[]>([]);
  const { addToast } = useToast();

  const {
    register,
    handleSubmit,
    reset,
    setError,
    formState: { errors, isSubmitting },
  } = useForm<CreateBudgetRequest>();

  useEffect(() => {
    if (isOpen) {
      listCategories({ type: 'EXPENSE', size: 100 }).then(res => setCategories(res.content));
    }
  }, [isOpen]);

  useEffect(() => {
    if (budget) {
      reset({
        categoryId: budget.categoryId,
        yearMonth: budget.yearMonth,
        amount: budget.amount,
      });
    } else {
      reset({
        categoryId: undefined as unknown as number,
        yearMonth: currentMonth,
        amount: undefined as unknown as number,
      });
    }
  }, [budget, currentMonth, reset]);

  const onSubmit = async (data: CreateBudgetRequest) => {
    try {
      if (budget) {
        await updateBudget(budget.id, { amount: data.amount });
        addToast('Budget updated successfully', 'success');
      } else {
        await createBudget({
          ...data,
          categoryId: Number(data.categoryId),
        });
        addToast('Budget created successfully', 'success');
      }
      onSaved();
      onClose();
    } catch (err) {
      if (axios.isAxiosError(err) && err.response?.status === 400 && err.response.data.errors) {
        const errors = err.response.data.errors;
        Object.entries(errors).forEach(([field, message]) => {
          setError(field as keyof CreateBudgetRequest, { message: message as string });
        });
      } else {
        addToast('Failed to save budget. Please try again.', 'error');
      }
    }
  };

  return (
    <Modal
      isOpen={isOpen}
      onClose={onClose}
      title={budget ? 'Edit Budget' : 'Add Budget'}
    >
      <form onSubmit={handleSubmit(onSubmit)} className="space-y-4">
        <Select
          label="Category"
          id="categoryId"
          error={errors.categoryId?.message}
          options={categories.map(c => ({
            value: String(c.id),
            label: c.name,
          }))}
          placeholder="Select expense category..."
          disabled={!!budget}
          {...register('categoryId', { required: 'Category is required' })}
        />

        <Input
          label="Month"
          id="yearMonth"
          type="month"
          error={errors.yearMonth?.message}
          disabled={!!budget}
          {...register('yearMonth', { required: 'Month is required' })}
        />

        <Input
          label="Budget Amount"
          id="amount"
          type="number"
          step="0.01"
          error={errors.amount?.message}
          {...register('amount', {
            required: 'Amount is required',
            min: { value: 0.01, message: 'Amount must be at least 0.01' },
            valueAsNumber: true,
          })}
        />

        <div className="flex gap-3 pt-2">
          <Button
            type="button"
            variant="secondary"
            className="flex-1"
            onClick={onClose}
            disabled={isSubmitting}
          >
            Cancel
          </Button>
          <Button
            type="submit"
            variant="primary"
            className="flex-1"
            isLoading={isSubmitting}
          >
            Save
          </Button>
        </div>
      </form>
    </Modal>
  );
}