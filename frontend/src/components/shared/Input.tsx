import { forwardRef, type InputHTMLAttributes } from 'react';

interface InputProps extends InputHTMLAttributes<HTMLInputElement> {
  label: string;
  error?: string;
  id: string;
}

export const Input = forwardRef<HTMLInputElement, InputProps>(
  ({ label, error, id, className = '', ...props }, ref) => {
    return (
      <div className="flex flex-col gap-1">
        <label htmlFor={id} className="text-sm font-medium text-gray-700 dark:text-gray-300">
          {label}
        </label>
        <input
          ref={ref}
          id={id}
          className={[
            'px-3 py-2 rounded-md border transition-colors',
            'focus:outline-none focus:ring-2 focus:ring-blue-600 focus:border-blue-600',
            'bg-white dark:bg-gray-800 text-gray-900 dark:text-gray-100',
            error ? 'border-red-500' : 'border-gray-300 dark:border-gray-600',
            className,
          ]
            .filter(Boolean)
            .join(' ')}
          {...props}
        />
        {error && <p className="text-red-600 dark:text-red-400 text-xs mt-1">{error}</p>}
      </div>
    );
  },
);

Input.displayName = 'Input';
