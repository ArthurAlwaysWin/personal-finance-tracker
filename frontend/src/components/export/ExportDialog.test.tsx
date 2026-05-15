import { describe, it, expect, vi } from 'vitest';
import { render, screen, fireEvent, waitFor } from '@testing-library/react';
import { ExportDialog } from './ExportDialog';
import type { TransactionSearchRequest } from '../../types/transaction';

const defaultProps = {
  isOpen: true,
  onClose: vi.fn(),
  currentFilters: {} as TransactionSearchRequest,
  onExport: vi.fn().mockResolvedValue(undefined),
  isExporting: false,
};

describe('ExportDialog', () => {
  it('renders when open', () => {
    render(<ExportDialog {...defaultProps} />);
    expect(screen.getByText('Export Transactions')).toBeInTheDocument();
    expect(screen.getByText('CSV')).toBeInTheDocument();
    expect(screen.getByText('JSON')).toBeInTheDocument();
  });

  it('does not render when closed', () => {
    render(<ExportDialog {...defaultProps} isOpen={false} />);
    expect(screen.queryByText('Export Transactions')).not.toBeInTheDocument();
  });

  it('defaults to CSV format', () => {
    render(<ExportDialog {...defaultProps} />);
    const csvRadio = screen.getByRole('radio', { name: 'CSV' });
    expect(csvRadio).toBeChecked();
  });

  it('allows format selection', () => {
    render(<ExportDialog {...defaultProps} />);
    const jsonRadio = screen.getByRole('radio', { name: 'JSON' });
    fireEvent.click(jsonRadio);
    expect(jsonRadio).toBeChecked();
  });

  it('displays all exportable fields', () => {
    render(<ExportDialog {...defaultProps} />);
    expect(screen.getByText('Date')).toBeInTheDocument();
    expect(screen.getByText('Amount')).toBeInTheDocument();
    expect(screen.getByText('Type')).toBeInTheDocument();
    expect(screen.getByText('Category')).toBeInTheDocument();
    expect(screen.getByText('Account')).toBeInTheDocument();
    expect(screen.getByText('Notes')).toBeInTheDocument();
    expect(screen.getByText('Created At')).toBeInTheDocument();
  });

  it('allows field selection', () => {
    render(<ExportDialog {...defaultProps} />);
    const dateCheckbox = screen.getByRole('checkbox', { name: 'Date' });
    expect(dateCheckbox).toBeChecked();
    fireEvent.click(dateCheckbox);
    expect(dateCheckbox).not.toBeChecked();
  });

  it('has select all / deselect all toggle', () => {
    render(<ExportDialog {...defaultProps} />);
    const toggleButton = screen.getByText('Deselect All');
    expect(toggleButton).toBeInTheDocument();
    fireEvent.click(toggleButton);
    expect(screen.getByText('Select All')).toBeInTheDocument();
  });

  it('calls onClose when cancel is clicked', () => {
    const onClose = vi.fn();
    render(<ExportDialog {...defaultProps} onClose={onClose} />);
    fireEvent.click(screen.getByText('Cancel'));
    expect(onClose).toHaveBeenCalled();
  });

  it('calls onExport with correct data', async () => {
    const onExport = vi.fn().mockResolvedValue(undefined);
    render(<ExportDialog {...defaultProps} onExport={onExport} />);
    fireEvent.click(screen.getByText('Export'));
    await waitFor(() => {
      expect(onExport).toHaveBeenCalledWith(
        expect.objectContaining({
          format: 'CSV',
          fields: expect.arrayContaining(['date', 'amount', 'type']),
        })
      );
    });
  });

  it('shows error when no fields selected', async () => {
    render(<ExportDialog {...defaultProps} />);
    const toggleButton = screen.getByText('Deselect All');
    fireEvent.click(toggleButton);
    expect(screen.getByText('Select All')).toBeInTheDocument();
    const exportButton = screen.getByRole('button', { name: /export/i });
    expect(exportButton).toBeDisabled();
  });

  it('disables export button when exporting', () => {
    render(<ExportDialog {...defaultProps} isExporting={true} />);
    const exportButton = screen.getByRole('button', { name: /exporting/i });
    expect(exportButton).toBeDisabled();
  });
});
