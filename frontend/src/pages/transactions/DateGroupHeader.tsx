interface DateGroupHeaderProps {
  date: string;
}

export function DateGroupHeader({ date }: DateGroupHeaderProps) {
  const formattedDate = new Date(date + 'T00:00:00').toLocaleDateString('en-AU', {
    weekday: 'short',
    month: 'short',
    day: 'numeric',
    year: 'numeric',
  });

  return (
    <div className="text-xs text-gray-500 uppercase font-semibold py-2 px-1 sticky top-0 bg-gray-50 z-10">
      {formattedDate}
    </div>
  );
}
