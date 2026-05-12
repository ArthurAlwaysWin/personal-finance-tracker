import { useEffect, useState } from 'react';
import { X } from 'lucide-react';

export interface ToastData {
  id: string;
  message: string;
  type: 'success' | 'error';
}

interface ToastProps extends ToastData {
  onDismiss: (id: string) => void;
}

export function Toast({ id, message, type, onDismiss }: ToastProps) {
  const [isVisible, setIsVisible] = useState(false);

  useEffect(() => {
    requestAnimationFrame(() => setIsVisible(true));

    const timer = setTimeout(() => {
      onDismiss(id);
    }, 4000);

    return () => clearTimeout(timer);
  }, [id, onDismiss]);

  return (
    <div
      className={[
        'bg-white dark:bg-gray-800 shadow-lg rounded-r-lg px-4 py-3 flex items-center gap-3 min-w-[300px] max-w-[400px]',
        'border-l-4 transition-all duration-300 ease-in-out',
        type === 'success' ? 'border-green-600 dark:border-green-500' : 'border-red-600 dark:border-red-500',
        isVisible
          ? 'opacity-100 translate-x-0'
          : 'opacity-0 translate-x-full',
      ].join(' ')}
    >
      <p className="flex-1 text-sm text-gray-700 dark:text-gray-300">{message}</p>
      <button
        onClick={() => onDismiss(id)}
        className="h-6 w-6 flex items-center justify-center rounded text-gray-400 hover:text-gray-600 dark:hover:text-gray-200 hover:bg-gray-100 dark:hover:bg-gray-700 transition-colors"
        aria-label="Dismiss"
      >
        <X className="h-4 w-4" />
      </button>
    </div>
  );
}
