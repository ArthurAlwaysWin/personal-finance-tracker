export type CategoryType = 'INCOME' | 'EXPENSE';

export interface CategoryResponse {
  id: number;
  name: string;
  nameEn: string;
  type: CategoryType;
  icon: string;
  isDefault: boolean;
  createdAt: string;
  updatedAt: string;
}

export interface CreateCategoryRequest {
  name: string;
  nameEn: string;
  type: CategoryType;
  icon?: string;
}

export interface UpdateCategoryRequest {
  name: string;
  nameEn: string;
  icon?: string;
}
