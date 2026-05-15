import { EXPORTABLE_FIELDS, type ExportableField } from '../../types/export';

interface ExportFieldSelectorProps {
  selectedFields: ExportableField[];
  onChange: (fields: ExportableField[]) => void;
}

export function ExportFieldSelector({ selectedFields, onChange }: ExportFieldSelectorProps) {
  const allSelected = selectedFields.length === EXPORTABLE_FIELDS.length;

  const toggleField = (field: ExportableField) => {
    if (selectedFields.includes(field)) {
      onChange(selectedFields.filter((f) => f !== field));
    } else {
      onChange([...selectedFields, field]);
    }
  };

  const toggleAll = () => {
    if (allSelected) {
      onChange([]);
    } else {
      onChange(EXPORTABLE_FIELDS.map((f) => f.value));
    }
  };

  return (
    <div className="space-y-3">
      <div className="flex items-center justify-between">
        <label className="text-sm font-medium text-gray-700 dark:text-gray-300">
          Fields to export
        </label>
        <button
          type="button"
          onClick={toggleAll}
          className="text-sm text-blue-600 hover:text-blue-700 font-medium"
        >
          {allSelected ? 'Deselect All' : 'Select All'}
        </button>
      </div>
      <div className="grid grid-cols-2 gap-2">
        {EXPORTABLE_FIELDS.map(({ value, label }) => (
          <label
            key={value}
            className="flex items-center gap-2 p-2 rounded-md hover:bg-gray-50 dark:hover:bg-gray-700 cursor-pointer"
          >
            <input
              type="checkbox"
              checked={selectedFields.includes(value)}
              onChange={() => toggleField(value)}
              className="h-4 w-4 rounded border-gray-300 text-blue-600 focus:ring-blue-500"
            />
            <span className="text-sm text-gray-700 dark:text-gray-300">{label}</span>
          </label>
        ))}
      </div>
    </div>
  );
}
