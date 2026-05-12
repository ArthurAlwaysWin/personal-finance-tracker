import { useState, useCallback, useRef } from 'react';
import { exportTransactions, downloadBlob, generateFilename } from '../api/export';
import type { ExportRequest, ExportFormat } from '../types/export';

interface UseExportReturn {
  isExporting: boolean;
  error: string | null;
  exportData: (request: ExportRequest) => Promise<void>;
  cancelExport: () => void;
}

export function useExport(): UseExportReturn {
  const [isExporting, setIsExporting] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const abortControllerRef = useRef<AbortController | null>(null);

  const exportData = useCallback(async (request: ExportRequest) => {
    setIsExporting(true);
    setError(null);

    const controller = new AbortController();
    abortControllerRef.current = controller;

    try {
      const blob = await exportTransactions(request, controller.signal);
      const filename = generateFilename(request.format as ExportFormat);
      downloadBlob(blob, filename);
    } catch (err: unknown) {
      if (err instanceof Error && err.name === 'AbortError') {
        return;
      }
      const message = err instanceof Error ? err.message : 'Export failed. Please try again.';
      setError(message);
      throw err;
    } finally {
      setIsExporting(false);
      abortControllerRef.current = null;
    }
  }, []);

  const cancelExport = useCallback(() => {
    abortControllerRef.current?.abort();
  }, []);

  return { isExporting, error, exportData, cancelExport };
}
