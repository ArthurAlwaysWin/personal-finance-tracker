import { useEffect } from 'react';
import { useForm } from 'react-hook-form';
import axios from 'axios';
import { Modal } from '../../components/shared/Modal';
import { Input } from '../../components/shared/Input';
import { Select } from '../../components/shared/Select';
import { Button } from '../../components/shared/Button';
import { useToast } from '../../components/shared/ToastContainer';
import { createAccount, updateAccount } from '../../api/accounts';
import type { AccountResponse, CreateAccountRequest } from '../../types/account';

interface AccountFormModalProps {
  isOpen: boolean;
  onClose: () => void;
  account: AccountResponse | null;
  onSaved: () => void;
}

export function AccountFormModal({
  isOpen,
  onClose,
  account,
  onSaved,
}: AccountFormModalProps) {
  const { addToast } = useToast();

  const {
    register,
    handleSubmit,
    reset,
    setError,
    formState: { errors, isSubmitting },
  } = useForm<CreateAccountRequest>();

  useEffect(() => {
    if (account) {
      reset({
        name: account.name,
        accountType: account.accountType,
        initialBalance: account.initialBalance,
        currency: account.currency,
      });
    } else {
      reset({ name: '', accountType: 'BANK_CARD', initialBalance: 0, currency: 'CNY' });
    }
  }, [account, reset, isOpen]);

  const onSubmit = async (data: CreateAccountRequest) => {
    try {
      if (account) {
        await updateAccount(account.id, data);
        addToast('Account updated successfully', 'success');
      } else {
        await createAccount(data);
        addToast('Account added successfully', 'success');
      }
      onSaved();
      onClose();
    } catch (err) {
      if (axios.isAxiosError(err) && err.response?.status === 400 && err.response.data.errors) {
        Object.entries(err.response.data.errors).forEach(([field, message]) => {
          setError(field as keyof CreateAccountRequest, { message: message as string });
        });
      } else {
        addToast('Failed to save account. Please try again.', 'error');
      }
    }
  };

  return (
    <Modal
      isOpen={isOpen}
      onClose={onClose}
      title={account ? 'Edit Account' : 'Add Account'}
    >
      <form onSubmit={handleSubmit(onSubmit)} className="space-y-4">
        <Input
          label="Account Name"
          id="name"
          error={errors.name?.message}
          {...register('name', { required: 'Account name is required', maxLength: { value: 100, message: 'Name must be 100 characters or less' } })}
        />

        <Select
          label="Account Type"
          id="accountType"
          error={errors.accountType?.message}
          options={[
            { value: 'BANK_CARD', label: 'Bank Card' },
            { value: 'ALIPAY', label: 'Alipay' },
            { value: 'WECHAT', label: 'WeChat' },
            { value: 'CASH', label: 'Cash' },
            { value: 'OTHER', label: 'Other' },
          ]}
          {...register('accountType', { required: 'Account type is required' })}
        />

        <Input
          label="Initial Balance"
          id="initialBalance"
          type="number"
          step="0.01"
          error={errors.initialBalance?.message}
          {...register('initialBalance', {
            required: 'Initial balance is required',
            min: { value: 0, message: 'Balance must be 0 or greater' },
            valueAsNumber: true,
          })}
        />

        <Input
          label="Currency"
          id="currency"
          placeholder="CNY"
          error={errors.currency?.message}
          {...register('currency', { maxLength: { value: 10, message: 'Currency must be 10 characters or less' } })}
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
