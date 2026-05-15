import client from './client';
import type {
  CategoryResponse,
  CreateCategoryRequest,
  UpdateCategoryRequest,
} from '../types/category';
import type { PageResponse } from '../types/pagination';

export const listCategories = (params?: {
  type?: string;
  includeDeleted?: boolean;
  page?: number;
  size?: number;
}) => client.get<PageResponse<CategoryResponse>>('/categories', { params }).then((res) => res.data);

export const getCategory = (id: number) =>
  client.get<CategoryResponse>(`/categories/${id}`).then((res) => res.data);

export const createCategory = (data: CreateCategoryRequest) =>
  client.post<CategoryResponse>('/categories', data).then((res) => res.data);

export const updateCategory = (id: number, data: UpdateCategoryRequest) =>
  client.put<CategoryResponse>(`/categories/${id}`, data).then((res) => res.data);

export const deleteCategory = (id: number) => client.delete<void>(`/categories/${id}`);
