import { useEffect } from 'react';
import { useForm } from 'react-hook-form';
import axios from 'axios';
import { Modal } from '../../components/shared/Modal';
import { Input } from '../../components/shared/Input';
import { Button } from '../../components/shared/Button';
import { useToast } from '../../components/shared/ToastContainer';
import { createExchangeRate, updateExchangeRate } from '../../api/exchangeRates';
import type {
  ExchangeRateResponse,
  CreateExchangeRateRequest,
  UpdateExchangeRateRequest,
} from '../../types/exchangeRate';

interface ExchangeRateFormModalProps {
  isOpen: boolean;
  onClose: () => void;
  onSuccess: () => void;
  editRate?: ExchangeRateResponse | null;
}

interface CreateFormValues {
  fromCurrency: string;
  toCurrency: string;
  rate: number;
}

interface EditFormValues {
  rate: number;
  active: boolean;
}

export function ExchangeRateFormModal({
  isOpen,
  onClose,
  onSuccess,
  editRate,
}: ExchangeRateFormModalProps) {
  const { addToast } = useToast();
  const isEdit = !!editRate;

  const {
    register,
    handleSubmit,
    reset,
    setError,
    formState: { errors, isSubmitting },
  } = useForm<CreateFormValues | EditFormValues>();

  useEffect(() => {
    if (isOpen) {
      if (editRate) {
        reset({
          rate: parseFloat(editRate.rate),
          active: editRate.active,
        } as any);
      } else {
        reset({
          fromCurrency: '',
          toCurrency: '',
          rate: undefined as any,
        } as any);
      }
    }
  }, [isOpen, editRate, reset]);

  const onSubmit = async (data: CreateFormValues | EditFormValues) => {
    try {
      if (isEdit && editRate) {
        const updateData: UpdateExchangeRateRequest = {
          rate: (data as EditFormValues).rate,
          active: (data as EditFormValues).active,
        };
        await updateExchangeRate(editRate.id, updateData);
        addToast('Exchange rate updated successfully', 'success');
      } else {
        const createData: CreateExchangeRateRequest = {
          fromCurrency: (data as CreateFormValues).fromCurrency.toUpperCase(),
          toCurrency: (data as CreateFormValues).toCurrency.toUpperCase(),
          rate: (data as CreateFormValues).rate,
        };
        if (createData.fromCurrency === createData.toCurrency) {
          setError('toCurrency', { message: 'Source and target currency must be different' });
          return;
        }
        await createExchangeRate(createData);
        addToast('Exchange rate created successfully', 'success');
      }
      onSuccess();
      onClose();
    } catch (err) {
      if (axios.isAxiosError(err) && err.response?.status === 400 && err.response.data.errors) {
        const errors = err.response.data.errors;
        Object.entries(errors).forEach(([field, message]) => {
          setError(field as any, { message: message as string });
        });
      } else {
        addToast(
          `Failed to ${isEdit ? 'update' : 'create'} exchange rate. Please try again.`,
          'error'
        );
      }
    }
  };

  return (
    <Modal
      isOpen={isOpen}
      onClose={onClose}
      title={isEdit ? 'Edit Exchange Rate' : 'New Exchange Rate'}
    >
      <form onSubmit={handleSubmit(onSubmit)} className="space-y-4">
        {!isEdit && (
          <>
            <Input
              label="From Currency"
              id="fromCurrency"
              placeholder="AUD"
              error={(errors as any).fromCurrency?.message}
              {...register(
                'fromCurrency' as any,
                {
                  required: 'Source currency is required',
                  minLength: { value: 3, message: 'Must be 3 characters' },
                  maxLength: { value: 3, message: 'Must be 3 characters' },
                } as any
              )}
            />

            <Input
              label="To Currency"
              id="toCurrency"
              placeholder="CNY"
              error={(errors as any).toCurrency?.message}
              {...register(
                'toCurrency' as any,
                {
                  required: 'Target currency is required',
                  minLength: { value: 3, message: 'Must be 3 characters' },
                  maxLength: { value: 3, message: 'Must be 3 characters' },
                } as any
              )}
            />
          </>
        )}

        <Input
          label="Rate"
          id="rate"
          type="number"
          step="0.000001"
          error={(errors as any).rate?.message}
          {...register(
            'rate' as any,
            {
              required: 'Rate is required',
              min: { value: 0.000001, message: 'Rate must be greater than 0' },
              valueAsNumber: true,
            } as any
          )}
        />

        {isEdit && (
          <div className="flex items-center gap-3">
            <input
              type="checkbox"
              id="active"
              className="h-4 w-4 rounded border-gray-300 text-blue-600 focus:ring-blue-500"
              {...register('active' as any)}
            />
            <label htmlFor="active" className="text-sm text-gray-700 dark:text-gray-300">
              Active
            </label>
          </div>
        )}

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
          <Button type="submit" variant="primary" className="flex-1" isLoading={isSubmitting}>
            {isEdit ? 'Update Rate' : 'Create Rate'}
          </Button>
        </div>
      </form>
    </Modal>
  );
}
