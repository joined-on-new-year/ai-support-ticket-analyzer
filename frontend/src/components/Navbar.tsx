import { LogOut, ShieldCheck, Ticket } from 'lucide-react';
import type { UserSummary } from '../types/ticket';

interface NavbarProps {
  user: UserSummary;
  onLogout: () => void;
  onGoHome: () => void;
}

export function Navbar({ user, onLogout, onGoHome }: NavbarProps) {
  return (
    <header className="sticky top-0 z-20 border-b border-slate-200 bg-white">
      <div className="mx-auto flex h-16 max-w-7xl items-center justify-between px-4 sm:px-6 lg:px-8">
        <button
          type="button"
          onClick={onGoHome}
          className="flex cursor-pointer items-center gap-2.5 text-left"
        >
          <div className="flex h-9 w-9 items-center justify-center rounded-lg bg-slate-900 text-white">
            <Ticket className="h-5 w-5" />
          </div>
          <div>
            <p className="text-sm font-bold text-slate-900">AI Support Ticket Analyzer</p>
            <p className="text-xs text-slate-500">Enterprise Incident Triage Console</p>
          </div>
        </button>

        <div className="flex items-center gap-4">
          <div className="hidden items-center gap-2 rounded-lg border border-slate-200 bg-slate-50 px-3 py-1.5 sm:flex">
            <ShieldCheck className="h-4 w-4 text-emerald-600" />
            <div className="text-xs">
              <p className="font-semibold text-slate-800">{user.fullName}</p>
              <p className="text-slate-500">
                {user.username} · {user.role}
              </p>
            </div>
          </div>

          <button
            type="button"
            onClick={onLogout}
            className="inline-flex cursor-pointer items-center gap-1.5 rounded-lg border border-slate-300 bg-white px-3 py-1.5 text-xs font-semibold text-slate-700 transition hover:bg-slate-50"
          >
            <LogOut className="h-3.5 w-3.5" />
            Sign Out
          </button>
        </div>
      </div>
    </header>
  );
}
