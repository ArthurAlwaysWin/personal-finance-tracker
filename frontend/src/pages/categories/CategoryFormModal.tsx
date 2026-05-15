import { useEffect } from 'react';
import { useForm } from 'react-hook-form';
import axios from 'axios';
import { Modal } from '../../components/shared/Modal';
import { Input } from '../../components/shared/Input';
import { Select } from '../../components/shared/Select';
import { Button } from '../../components/shared/Button';
import { useToast } from '../../components/shared/ToastContainer';
import { createCategory, updateCategory } from '../../api/categories';
import type { CategoryResponse, CreateCategoryRequest } from '../../types/category';

interface CategoryFormModalProps {
  isOpen: boolean;
  onClose: () => void;
  category: CategoryResponse | null;
  onSaved: () => void;
}

export function CategoryFormModal({ isOpen, onClose, category, onSaved }: CategoryFormModalProps) {
  const { addToast } = useToast();

  const {
    register,
    handleSubmit,
    reset,
    setError,
    formState: { errors, isSubmitting },
  } = useForm<CreateCategoryRequest>();

  useEffect(() => {
    if (category) {
      reset({
        name: category.name,
        nameEn: category.nameEn,
        type: category.type,
        icon: category.icon || '',
      });
    } else {
      reset({ name: '', nameEn: '', type: 'EXPENSE', icon: '' });
    }
  }, [category, reset, isOpen]);

  const onSubmit = async (data: CreateCategoryRequest) => {
    try {
      if (category) {
        await updateCategory(category.id, {
          name: data.name,
          nameEn: data.nameEn,
          icon: data.icon || undefined,
        });
        addToast('Category updated successfully', 'success');
      } else {
        await createCategory(data);
        addToast('Category added successfully', 'success');
      }
      onSaved();
      onClose();
    } catch (err) {
      if (axios.isAxiosError(err) && err.response?.status === 400 && err.response.data.errors) {
        Object.entries(err.response.data.errors).forEach(([field, message]) => {
          setError(field as keyof CreateCategoryRequest, { message: message as string });
        });
      } else {
        addToast('Failed to save category. Please try again.', 'error');
      }
    }
  };

  return (
    <Modal isOpen={isOpen} onClose={onClose} title={category ? 'Edit Category' : 'Add Category'}>
      <form onSubmit={handleSubmit(onSubmit)} className="space-y-4">
        <Input
          label="Category Name"
          id="name"
          placeholder="e.g., 餐饮"
          error={errors.name?.message}
          {...register('name', {
            required: 'Category name is required',
            maxLength: { value: 50, message: 'Name must be 50 characters or less' },
          })}
        />

        <Input
          label="English Name"
          id="nameEn"
          placeholder="e.g., Food"
          error={errors.nameEn?.message}
          {...register('nameEn', {
            required: 'English name is required',
            maxLength: { value: 50, message: 'Name must be 50 characters or less' },
          })}
        />

        <div>
          <Select
            label="Type"
            id="type"
            error={errors.type?.message}
            options={[
              { value: 'EXPENSE', label: 'Expense' },
              { value: 'INCOME', label: 'Income' },
            ]}
            disabled={!!category}
            {...register('type', { required: 'Type is required' })}
          />
          {category && (
            <p className="text-xs text-gray-400 mt-1">Type cannot be changed after creation</p>
          )}
        </div>

        <Input
          label="Icon (optional)"
          id="icon"
          placeholder="e.g., utensils"
          error={errors.icon?.message}
          {...register('icon', {
            maxLength: { value: 50, message: 'Icon must be 50 characters or less' },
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
          <Button type="submit" variant="primary" className="flex-1" isLoading={isSubmitting}>
            Save
          </Button>
        </div>
      </form>
    </Modal>
  );
}
