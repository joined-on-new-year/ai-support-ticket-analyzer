import type { ReactNode } from 'react';

interface StatCardProps {
  label: string;
  value: number;
  icon: ReactNode;
  accent?: 'slate' | 'red' | 'amber' | 'indigo';
}

const ACCENT_MAP = {
  slate: 'bg-slate-100 text-slate-700',
  red: 'bg-red-50 text-red-600',
  amber: 'bg-amber-50 text-amber-600',
  indigo: 'bg-indigo-50 text-indigo-600',
};

export function StatCard({ label, value, icon, accent = 'slate' }: StatCardProps) {
  return (
    <div className="flex items-center justify-between rounded-xl border border-slate-200 bg-white p-5 shadow-xs">
      <div>
        <p className="text-xs font-medium tracking-wide text-slate-500 uppercase">{label}</p>
        <p className="mt-1.5 text-3xl font-bold text-slate-900">{value}</p>
      </div>
      <div className={`flex h-11 w-11 items-center justify-center rounded-lg ${ACCENT_MAP[accent]}`}>
        {icon}
      </div>
    </div>
  );
}
