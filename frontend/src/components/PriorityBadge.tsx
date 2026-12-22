import type { Priority } from '../types/ticket';

const PRIORITY_STYLES: Record<Priority, string> = {
  P1: 'bg-red-50 text-red-700 border-red-200',
  P2: 'bg-orange-50 text-orange-700 border-orange-200',
  P3: 'bg-amber-50 text-amber-700 border-amber-200',
  P4: 'bg-slate-100 text-slate-700 border-slate-200',
};

const PRIORITY_DOT: Record<Priority, string> = {
  P1: 'bg-red-600',
  P2: 'bg-orange-500',
  P3: 'bg-amber-500',
  P4: 'bg-slate-400',
};

export function PriorityBadge({ priority }: { priority: Priority }) {
  return (
    <span
      className={`inline-flex items-center gap-1.5 rounded-full border px-2.5 py-0.5 text-xs font-semibold ${PRIORITY_STYLES[priority]}`}
    >
      <span className={`h-1.5 w-1.5 rounded-full ${PRIORITY_DOT[priority]}`} />
      {priority}
    </span>
  );
}
