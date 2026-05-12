import client from './client';
import type { ExportRequest } from '../types/export';

export const exportTransactions = async (
  request: ExportRequest,
  signal?: AbortSignal
): Promise<Blob> => {
  const response = await client.post('/transactions/export', request, {
    responseType: 'blob',
    signal,
  });
  return response.data;
};

export const downloadBlob = (blob: Blob, filename: string): void => {
  const url = URL.createObjectURL(blob);
  const link = document.createElement('a');
  link.href = url;
  link.download = filename;
  document.body.appendChild(link);
  link.click();
  document.body.removeChild(link);
  URL.revokeObjectURL(url);
};

export const generateFilename = (format: 'CSV' | 'JSON'): string => {
  const date = new Date().toISOString().split('T')[0];
  return `transactions_${date}.${format.toLowerCase()}`;
};
