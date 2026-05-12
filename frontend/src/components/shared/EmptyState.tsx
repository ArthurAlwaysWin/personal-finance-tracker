import type { ReactNode } from 'react';
import { Button } from './Button';

interface EmptyStateProps {
  icon?: ReactNode;
  heading: string;
  body: string;
  ctaLabel?: string;
  onCtaClick?: () => void;
}

export function EmptyState({
  icon,
  heading,
  body,
  ctaLabel,
  onCtaClick,
}: EmptyStateProps) {
  return (
    <div className="flex flex-col items-center justify-center py-12 text-center">
      {icon && <div className="text-gray-400 dark:text-gray-500 mb-4 h-12 w-12">{icon}</div>}
      <h3 className="text-xl font-semibold text-gray-900 dark:text-gray-100 mt-4">{heading}</h3>
      <p className="text-sm text-gray-500 dark:text-gray-400 mt-2 max-w-sm">{body}</p>
      {ctaLabel && onCtaClick && (
        <Button variant="primary" className="mt-6" onClick={onCtaClick}>
          {ctaLabel}
        </Button>
      )}
    </div>
  );
}
