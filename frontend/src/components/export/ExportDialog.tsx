import { useState } from 'react';
import { Download } from 'lucide-react';
import { Modal } from '../shared/Modal';
import { Button } from '../shared/Button';
import { ExportFieldSelector } from './ExportFieldSelector';
import { EXPORTABLE_FIELDS, type ExportRequest, type ExportFormat, type ExportableField } from '../../types/export';
import type { TransactionSearchRequest } from '../../types/transaction';

interface ExportDialogProps {
  isOpen: boolean;
  onClose: () => void;
  currentFilters: TransactionSearchRequest;
  onExport: (request: ExportRequest) => Promise<void>;
  isExporting: boolean;
}

export function ExportDialog({
  isOpen,
  onClose,
  currentFilters,
  onExport,
  isExporting,
}: ExportDialogProps) {
  const [format, setFormat] = useState<ExportFormat>('CSV');
  const [selectedFields, setSelectedFields] = useState<ExportableField[]>(
    EXPORTABLE_FIELDS.map(f => f.value)
  );
  const [startDate, setStartDate] = useState(currentFilters.startDate ?? '');
  const [endDate, setEndDate] = useState(currentFilters.endDate ?? '');
  const [error, setError] = useState<string | null>(null);

  const handleExport = async () => {
    if (selectedFields.length === 0) {
      setError('Please select at least one field to export.');
      return;
    }

    setError(null);

    const request: ExportRequest = {
      format,
      fields: selectedFields,
      startDate: startDate || undefined,
      endDate: endDate || undefined,
      categoryId: currentFilters.categoryId,
      accountId: currentFilters.accountId,
      query: currentFilters.query,
      minAmount: currentFilters.minAmount,
      maxAmount: currentFilters.maxAmount,
    };

    try {
      await onExport(request);
      onClose();
    } catch {
      setError('Export failed. Please try again.');
    }
  };

  return (
    <Modal isOpen={isOpen} onClose={onClose} title="Export Transactions" maxWidth="max-w-lg">
      <div className="space-y-6">
        <div className="space-y-3">
          <label className="text-sm font-medium text-gray-700 dark:text-gray-300">Format</label>
          <div className="flex gap-4">
            <label className="flex items-center gap-2 cursor-pointer">
              <input
                type="radio"
                name="format"
                value="CSV"
                checked={format === 'CSV'}
                onChange={() => setFormat('CSV')}
                className="h-4 w-4 border-gray-300 dark:border-gray-600 text-blue-600 focus:ring-blue-500"
              />
              <span className="text-sm text-gray-700 dark:text-gray-300">CSV</span>
            </label>
            <label className="flex items-center gap-2 cursor-pointer">
              <input
                type="radio"
                name="format"
                value="JSON"
                checked={format === 'JSON'}
                onChange={() => setFormat('JSON')}
                className="h-4 w-4 border-gray-300 dark:border-gray-600 text-blue-600 focus:ring-blue-500"
              />
              <span className="text-sm text-gray-700 dark:text-gray-300">JSON</span>
            </label>
          </div>
        </div>

        <div className="space-y-3">
          <label className="text-sm font-medium text-gray-700 dark:text-gray-300">Date Range (optional)</label>
          <div className="grid grid-cols-2 gap-3">
            <div>
              <label className="block text-xs text-gray-500 dark:text-gray-400 mb-1">From</label>
              <input
                type="date"
                value={startDate}
                onChange={(e) => setStartDate(e.target.value)}
                className="w-full rounded-md border border-gray-300 dark:border-gray-600 px-3 py-2 text-sm focus:border-blue-500 focus:ring-1 focus:ring-blue-500 bg-white dark:bg-gray-800 text-gray-900 dark:text-gray-100"
              />
            </div>
            <div>
              <label className="block text-xs text-gray-500 dark:text-gray-400 mb-1">To</label>
              <input
                type="date"
                value={endDate}
                onChange={(e) => setEndDate(e.target.value)}
                className="w-full rounded-md border border-gray-300 dark:border-gray-600 px-3 py-2 text-sm focus:border-blue-500 focus:ring-1 focus:ring-blue-500 bg-white dark:bg-gray-800 text-gray-900 dark:text-gray-100"
              />
            </div>
          </div>
        </div>

        <ExportFieldSelector
          selectedFields={selectedFields}
          onChange={setSelectedFields}
        />

        {error && (
          <p className="text-sm text-red-600 dark:text-red-400">{error}</p>
        )}

        <div className="flex justify-end gap-3 pt-2">
          <Button variant="secondary" onClick={onClose} disabled={isExporting}>
            Cancel
          </Button>
          <Button
            variant="primary"
            onClick={handleExport}
            disabled={isExporting || selectedFields.length === 0}
            isLoading={isExporting}
          >
            {isExporting ? (
              'Exporting...'
            ) : (
              <>
                <Download className="h-4 w-4" />
                Export
              </>
            )}
          </Button>
        </div>
      </div>
    </Modal>
  );
}
