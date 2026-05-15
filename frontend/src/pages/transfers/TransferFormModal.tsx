import { useEffect, useState } from 'react';
import { useForm } from 'react-hook-form';
import axios from 'axios';
import { Modal } from '../../components/shared/Modal';
import { Input } from '../../components/shared/Input';
import { Select } from '../../components/shared/Select';
import { Button } from '../../components/shared/Button';
import { useToast } from '../../components/shared/ToastContainer';
import { listAccounts } from '../../api/accounts';
import { createTransfer } from '../../api/transfers';
import type { AccountResponse } from '../../types/account';
import type { CreateTransferRequest } from '../../types/transfer';

interface TransferFormModalProps {
  isOpen: boolean;
  onClose: () => void;
  onSaved: () => void;
}

export function TransferFormModal({ isOpen, onClose, onSaved }: TransferFormModalProps) {
  const [accounts, setAccounts] = useState<AccountResponse[]>([]);
  const { addToast } = useToast();

  const {
    register,
    handleSubmit,
    reset,
    setError,
    watch,
    formState: { errors, isSubmitting },
  } = useForm<CreateTransferRequest>();

  const sourceAccountId = watch('sourceAccountId');

  useEffect(() => {
    if (isOpen) {
      listAccounts({ size: 100 }).then(res => setAccounts(res.content));
    }
  }, [isOpen]);

  useEffect(() => {
    if (isOpen) {
      reset({
        sourceAccountId: undefined as any,
        destinationAccountId: undefined as any,
        amount: undefined as any,
        description: '',
      });
    }
  }, [isOpen, reset]);

  const onSubmit = async (data: CreateTransferRequest) => {
    try {
      await createTransfer({
        sourceAccountId: Number(data.sourceAccountId),
        destinationAccountId: Number(data.destinationAccountId),
        amount: Number(data.amount),
        description: data.description || undefined,
      });
      addToast('Transfer created successfully', 'success');
      onSaved();
      onClose();
    } catch (err) {
      if (axios.isAxiosError(err) && err.response?.status === 400 && err.response.data.errors) {
        const errors = err.response.data.errors;
        Object.entries(errors).forEach(([field, message]) => {
          setError(field as keyof CreateTransferRequest, { message: message as string });
        });
      } else {
        addToast('Failed to create transfer. Please try again.', 'error');
      }
    }
  };

  const accountOptions = accounts.map(a => ({ value: String(a.id), label: a.name }));
  const destinationOptions = accounts
    .filter(a => String(a.id) !== sourceAccountId)
    .map(a => ({ value: String(a.id), label: a.name }));

  return (
    <Modal isOpen={isOpen} onClose={onClose} title="New Transfer">
      <form onSubmit={handleSubmit(onSubmit)} className="space-y-4">
        <Select
          label="From Account"
          id="sourceAccountId"
          error={errors.sourceAccountId?.message}
          options={accountOptions}
          placeholder="Select source account..."
          {...register('sourceAccountId', { required: 'Source account is required' })}
        />

        <Select
          label="To Account"
          id="destinationAccountId"
          error={errors.destinationAccountId?.message}
          options={destinationOptions}
          placeholder="Select destination account..."
          {...register('destinationAccountId', { required: 'Destination account is required' })}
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

        <Input
          label="Description (optional)"
          id="description"
          error={errors.description?.message}
          {...register('description')}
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
            Create Transfer
          </Button>
        </div>
      </form>
    </Modal>
  );
}
