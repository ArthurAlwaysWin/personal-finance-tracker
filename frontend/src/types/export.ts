export type ExportFormat = 'CSV' | 'JSON';

export type ExportableField =
  | 'date'
  | 'description'
  | 'amount'
  | 'type'
  | 'category'
  | 'account'
  | 'notes'
  | 'createdAt';

export interface ExportRequest {
  format: ExportFormat;
  fields: ExportableField[];
  startDate?: string;
  endDate?: string;
  categoryId?: number;
  accountId?: number;
  query?: string;
  minAmount?: number;
  maxAmount?: number;
}

export const EXPORTABLE_FIELDS: { value: ExportableField; label: string }[] = [
  { value: 'date', label: 'Date' },
  { value: 'description', label: 'Description' },
  { value: 'amount', label: 'Amount' },
  { value: 'type', label: 'Type' },
  { value: 'category', label: 'Category' },
  { value: 'account', label: 'Account' },
  { value: 'notes', label: 'Notes' },
  { value: 'createdAt', label: 'Created At' },
];
