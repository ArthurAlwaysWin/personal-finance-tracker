import { useEffect, useState } from 'react';
import { Modal } from '../../components/shared/Modal';
import { Skeleton } from '../../components/shared/Skeleton';
import { Button } from '../../components/shared/Button';
import { getTransferPair } from '../../api/transfers';
import type { TransferPairResponse } from '../../types/transfer';

interface TransferPairDetailModalProps {
  transferId: number | null;
  isOpen: boolean;
  onClose: () => void;
}

export function TransferPairDetailModal({
  transferId,
  isOpen,
  onClose,
}: TransferPairDetailModalProps) {
  const [pair, setPair] = useState<TransferPairResponse | null>(null);
  const [isLoading, setIsLoading] = useState(false);

  useEffect(() => {
    if (isOpen && transferId) {
      setIsLoading(true);
      getTransferPair(transferId)
        .then((res) => setPair(res))
        .finally(() => setIsLoading(false));
    } else {
      setPair(null);
    }
  }, [isOpen, transferId]);

  return (
    <Modal isOpen={isOpen} onClose={onClose} title="Transfer Details" maxWidth="max-w-[700px]">
      {isLoading ? (
        <div className="space-y-4">
          <Skeleton variant="rect" className="h-32 w-full" />
          <Skeleton variant="rect" className="h-32 w-full" />
        </div>
      ) : pair ? (
        <div className="space-y-4">
          <div className="text-center text-sm text-gray-500 dark:text-gray-400">
            {new Date(pair.transferDate).toLocaleDateString()} — ${pair.amount.toFixed(2)}
            {pair.description && <span className="ml-2">— {pair.description}</span>}
          </div>

          <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
            <div className="border border-red-200 dark:border-red-900 rounded-lg p-4 bg-red-50 dark:bg-red-900/20">
              <h3 className="text-sm font-medium text-red-700 dark:text-red-400 mb-2">
                Debit (Source)
              </h3>
              <div className="space-y-1 text-sm">
                <p className="text-gray-900 dark:text-gray-100">
                  <span className="text-gray-500 dark:text-gray-400">Account:</span>{' '}
                  {pair.debitTransaction.accountName}
                </p>
                <p className="text-gray-900 dark:text-gray-100">
                  <span className="text-gray-500 dark:text-gray-400">Amount:</span> -$
                  {pair.debitTransaction.amount.toFixed(2)}
                </p>
                <p className="text-gray-900 dark:text-gray-100">
                  <span className="text-gray-500 dark:text-gray-400">Date:</span>{' '}
                  {new Date(pair.debitTransaction.date).toLocaleDateString()}
                </p>
                {pair.debitTransaction.notes && (
                  <p className="text-gray-900 dark:text-gray-100">
                    <span className="text-gray-500 dark:text-gray-400">Note:</span>{' '}
                    {pair.debitTransaction.notes}
                  </p>
                )}
              </div>
            </div>

            <div className="border border-green-200 dark:border-green-900 rounded-lg p-4 bg-green-50 dark:bg-green-900/20">
              <h3 className="text-sm font-medium text-green-700 dark:text-green-400 mb-2">
                Credit (Destination)
              </h3>
              <div className="space-y-1 text-sm">
                <p className="text-gray-900 dark:text-gray-100">
                  <span className="text-gray-500 dark:text-gray-400">Account:</span>{' '}
                  {pair.creditTransaction.accountName}
                </p>
                <p className="text-gray-900 dark:text-gray-100">
                  <span className="text-gray-500 dark:text-gray-400">Amount:</span> +$
                  {pair.creditTransaction.amount.toFixed(2)}
                </p>
                <p className="text-gray-900 dark:text-gray-100">
                  <span className="text-gray-500 dark:text-gray-400">Date:</span>{' '}
                  {new Date(pair.creditTransaction.date).toLocaleDateString()}
                </p>
                {pair.creditTransaction.notes && (
                  <p className="text-gray-900 dark:text-gray-100">
                    <span className="text-gray-500 dark:text-gray-400">Note:</span>{' '}
                    {pair.creditTransaction.notes}
                  </p>
                )}
              </div>
            </div>
          </div>

          <div className="flex gap-3 pt-2">
            <Button variant="secondary" className="flex-1" onClick={onClose}>
              Close
            </Button>
          </div>
        </div>
      ) : null}
    </Modal>
  );
}
