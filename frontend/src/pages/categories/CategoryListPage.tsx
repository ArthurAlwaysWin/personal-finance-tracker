import { useState, useEffect } from 'react';
import { Plus, Pencil, Trash2 } from 'lucide-react';
import { listCategories, deleteCategory } from '../../api/categories';
import { useToast } from '../../components/shared/ToastContainer';
import { Button } from '../../components/shared/Button';
import { Skeleton } from '../../components/shared/Skeleton';
import { EmptyState } from '../../components/shared/EmptyState';
import { ConfirmDialog } from '../../components/shared/ConfirmDialog';
import { CategoryFormModal } from './CategoryFormModal';
import type { CategoryResponse } from '../../types/category';

export function CategoryListPage() {
  const [categories, setCategories] = useState<CategoryResponse[]>([]);
  const [isLoading, setIsLoading] = useState(true);
  const [showForm, setShowForm] = useState(false);
  const [editingCategory, setEditingCategory] = useState<CategoryResponse | null>(null);
  const [deletingCategory, setDeletingCategory] = useState<CategoryResponse | null>(null);

  const { addToast } = useToast();

  const fetchCategories = async () => {
    try {
      const response = await listCategories({ size: 100 });
      setCategories(response.content);
    } catch (error) {
      addToast('Failed to load categories. Please try again.', 'error');
    } finally {
      setIsLoading(false);
    }
  };

  useEffect(() => {
    fetchCategories();
  }, []);

  const handleDelete = async () => {
    if (!deletingCategory) return;
    try {
      await deleteCategory(deletingCategory.id);
      setCategories((prev) => prev.filter((c) => c.id !== deletingCategory.id));
      addToast('Category deleted successfully', 'success');
      setDeletingCategory(null);
    } catch (error) {
      addToast('Failed to delete category. Please try again.', 'error');
    }
  };

  const handleSaved = () => {
    setIsLoading(true);
    fetchCategories();
  };

  const incomeCategories = categories.filter((c) => c.type === 'INCOME');
  const expenseCategories = categories.filter((c) => c.type === 'EXPENSE');

  if (isLoading) {
    return (
      <div>
        <div className="flex items-center justify-between mb-6">
          <h1 className="text-xl font-semibold text-gray-900 dark:text-gray-100">Categories</h1>
          <Button variant="primary" disabled>
            <Plus className="h-4 w-4" />
            Add Category
          </Button>
        </div>
        <div className="space-y-2">
          {[...Array(4)].map((_, i) => (
            <Skeleton key={i} variant="rect" className="h-14 w-full mb-2" />
          ))}
        </div>
      </div>
    );
  }

  if (categories.length === 0) {
    return (
      <div>
        <div className="flex items-center justify-between mb-6">
          <h1 className="text-xl font-semibold text-gray-900 dark:text-gray-100">Categories</h1>
          <Button variant="primary" onClick={() => setShowForm(true)}>
            <Plus className="h-4 w-4" />
            Add Category
          </Button>
        </div>
        <EmptyState
          heading="No categories yet"
          body="Create income and expense categories to organize your transactions."
          ctaLabel="Add Your First Category"
          onCtaClick={() => setShowForm(true)}
        />
        <CategoryFormModal
          isOpen={showForm}
          onClose={() => setShowForm(false)}
          category={null}
          onSaved={handleSaved}
        />
      </div>
    );
  }

  const renderCategoryRow = (category: CategoryResponse) => (
    <div
      key={category.id}
      className="flex items-center justify-between py-3 px-3 bg-white dark:bg-gray-800 rounded-lg shadow-sm border border-gray-200 dark:border-gray-700 mb-2"
    >
      <div className="flex items-center gap-3">
        <div className="w-8 h-8 rounded-full bg-gray-100 dark:bg-gray-700 flex items-center justify-center text-gray-500 dark:text-gray-400 text-xs">
          {category.icon || category.name.charAt(0)}
        </div>
        <div>
          <p className="text-sm text-gray-900 dark:text-gray-100">{category.name}</p>
          <p className="text-xs text-gray-500 dark:text-gray-400">{category.nameEn}</p>
        </div>
      </div>
      <div className="flex items-center gap-2">
        {category.isDefault && (
          <span className="text-xs bg-blue-50 dark:bg-blue-900/50 text-blue-600 dark:text-blue-400 px-2 py-0.5 rounded-full mr-2">
            Default
          </span>
        )}
        <button
          onClick={() => {
            setEditingCategory(category);
            setShowForm(true);
          }}
          className="p-1.5 text-gray-400 hover:text-blue-600 dark:hover:text-blue-400"
          aria-label="Edit category"
        >
          <Pencil size={16} />
        </button>
        {!category.isDefault && (
          <button
            onClick={() => setDeletingCategory(category)}
            className="p-1.5 text-gray-400 hover:text-red-600 dark:hover:text-red-400"
            aria-label="Delete category"
          >
            <Trash2 size={16} />
          </button>
        )}
      </div>
    </div>
  );

  return (
    <div>
      <div className="flex items-center justify-between mb-6">
        <h1 className="text-xl font-semibold text-gray-900 dark:text-gray-100">Categories</h1>
        <Button variant="primary" onClick={() => setShowForm(true)}>
          <Plus className="h-4 w-4" />
          Add Category
        </Button>
      </div>

      {expenseCategories.length > 0 && (
        <div>
          <h2 className="text-sm font-semibold text-gray-500 dark:text-gray-400 uppercase tracking-wider mb-3 mt-6">
            Expense
          </h2>
          {expenseCategories.map(renderCategoryRow)}
        </div>
      )}

      {incomeCategories.length > 0 && (
        <div>
          <h2 className="text-sm font-semibold text-gray-500 dark:text-gray-400 uppercase tracking-wider mb-3 mt-6">
            Income
          </h2>
          {incomeCategories.map(renderCategoryRow)}
        </div>
      )}

      <CategoryFormModal
        isOpen={showForm}
        onClose={() => {
          setShowForm(false);
          setEditingCategory(null);
        }}
        category={editingCategory}
        onSaved={handleSaved}
      />

      <ConfirmDialog
        isOpen={!!deletingCategory}
        onClose={() => setDeletingCategory(null)}
        onConfirm={handleDelete}
        title="Delete category"
        message="Existing transactions will keep this category but it will no longer be available for new entries."
        confirmLabel="Delete"
      />
    </div>
  );
}
