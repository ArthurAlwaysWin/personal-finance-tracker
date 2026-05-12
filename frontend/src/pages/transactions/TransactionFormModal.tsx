import { useEffect, useState } from 'react';
import { useForm } from 'react-hook-form';
import axios from 'axios';
import { Modal } from '../../components/shared/Modal';
import { Input } from '../../components/shared/Input';
import { Select } from '../../components/shared/Select';
import { Button } from '../../components/shared/Button';
import { useToast } from '../../components/shared/ToastContainer';
import { updateTransaction } from '../../api/transactions';
import { listAccounts } from '../../api/accounts';
import { listCategories } from '../../api/categories';
import { useCreateTransaction } from '../../hooks/useTransactions';
import type { TransactionResponse, CreateTransactionRequest } from '../../types/transaction';
import type { AccountResponse } from '../../types/account';
import type { CategoryResponse } from '../../types/category';

interface TransactionFormModalProps {
  isOpen: boolean;
  onClose: () => void;
  transaction: TransactionResponse | null;
  onSaved: () => void;
}

export function TransactionFormModal({
  isOpen,
  onClose,
  transaction,
  onSaved,
}: TransactionFormModalProps) {
  const [accounts, setAccounts] = useState<AccountResponse[]>([]);
  const [categories, setCategories] = useState<CategoryResponse[]>([]);
  const { addToast } = useToast();
  const { mutateAsync: createTransaction } = useCreateTransaction();

  const {
    register,
    handleSubmit,
    reset,
    setError,
    watch,
    formState: { errors, isSubmitting },
  } = useForm<CreateTransactionRequest>();

  const watchedType = watch('type');

  useEffect(() => {
    if (isOpen) {
      listAccounts({ size: 100 }).then(res => setAccounts(res.content));
      listCategories({ size: 100 }).then(res => setCategories(res.content));
    }
  }, [isOpen]);

  useEffect(() => {
    if (transaction) {
      reset({
        type: transaction.type,
        amount: transaction.amount,
        categoryId: transaction.categoryId,
        accountId: transaction.accountId,
        date: transaction.date,
        notes: transaction.notes || '',
      });
    } else {
      reset({
        type: 'EXPENSE',
        amount: undefined as any,
        categoryId: undefined as any,
        accountId: undefined as any,
        date: new Date().toISOString().split('T')[0],
        notes: '',
      });
    }
  }, [transaction, reset]);

  const onSubmit = async (data: CreateTransactionRequest) => {
    try {
      if (transaction) {
        await updateTransaction(transaction.id, {
          amount: data.amount,
          categoryId: Number(data.categoryId),
          accountId: Number(data.accountId),
          date: data.date,
          notes: data.notes || undefined,
        });
        addToast('Transaction updated successfully', 'success');
      } else {
        await createTransaction({
          ...data,
          categoryId: Number(data.categoryId),
          accountId: Number(data.accountId),
        });
        addToast('Transaction added successfully', 'success');
      }
      onSaved();
      onClose();
    } catch (err) {
      if (axios.isAxiosError(err) && err.response?.status === 400 && err.response.data.errors) {
        const errors = err.response.data.errors;
        Object.entries(errors).forEach(([field, message]) => {
          setError(field as keyof CreateTransactionRequest, { message: message as string });
        });
      } else {
        addToast('Failed to save transaction. Please try again.', 'error');
      }
    }
  };

  const filteredCategories = categories.filter(c => c.type === watchedType);

  return (
    <Modal
      isOpen={isOpen}
      onClose={onClose}
      title={transaction ? 'Edit Transaction' : 'Add Transaction'}
    >
      <form onSubmit={handleSubmit(onSubmit)} className="space-y-4">
        <Select
          label="Type"
          id="type"
          error={errors.type?.message}
          options={[
            { value: 'EXPENSE', label: 'Expense' },
            { value: 'INCOME', label: 'Income' },
          ]}
          {...register('type', { required: 'Type is required' })}
        />

        <Input
          label="Amount"
          id="amount"
          type="number"
          step="0.01"
          error={errors.amount?.message}
          {...register('amount', {
            required: 'Amount is required',
            min: { value: 0.01, message: 'Amount must be greater than 0' },
            valueAsNumber: true,
          })}
        />

        <Select
          label="Category"
          id="categoryId"
          error={errors.categoryId?.message}
          options={filteredCategories.map(c => ({
            value: String(c.id),
            label: c.name,
          }))}
          placeholder="Select category..."
          {...register('categoryId', { required: 'Category is required' })}
        />

        <Select
          label="Account"
          id="accountId"
          error={errors.accountId?.message}
          options={accounts.map(a => ({
            value: String(a.id),
            label: a.name,
          }))}
          placeholder="Select account..."
          {...register('accountId', { required: 'Account is required' })}
        />

        <Input
          label="Date"
          id="date"
          type="date"
          error={errors.date?.message}
          {...register('date', { required: 'Date is required' })}
        />

        <Input
          label="Notes (optional)"
          id="notes"
          error={errors.notes?.message}
          {...register('notes')}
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