import { useEffect, useMemo, useState } from 'react';
import {
  AlertCircle,
  AlertTriangle,
  ArrowRight,
  CheckCircle2,
  Clock,
  Flame,
  Inbox,
  Loader2,
  RefreshCw,
  Search,
} from 'lucide-react';
import { extractErrorMessage, fetchAssignedTickets } from '../api/client';
import { PriorityBadge } from '../components/PriorityBadge';
import { StatCard } from '../components/StatCard';
import { StatusBadge } from '../components/StatusBadge';
import type { Priority, Ticket, TicketStatus, Urgency } from '../types/ticket';
import { IMPACT_LABELS, URGENCY_LABELS } from '../utils/labels';

interface DashboardPageProps {
  onOpenTicket: (ticketId: number) => void;
}

export function DashboardPage({ onOpenTicket }: DashboardPageProps) {
  const [tickets, setTickets] = useState<Ticket[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  const [search, setSearch] = useState('');
  const [priorityFilter, setPriorityFilter] = useState<Priority | ''>('');
  const [urgencyFilter, setUrgencyFilter] = useState<Urgency | ''>('');
  const [statusFilter, setStatusFilter] = useState<TicketStatus | ''>('');

  const loadTickets = async () => {
    setLoading(true);
    setError(null);
    try {
      const data = await fetchAssignedTickets();
      setTickets(data);
    } catch (err) {
      setError(extractErrorMessage(err));
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    void loadTickets();
  }, []);

  const stats = useMemo(() => {
    return {
      total: tickets.length,
      p1Critical: tickets.filter((t) => t.priority === 'P1').length,
      highUrgency: tickets.filter((t) => t.urgency === 'HIGH' || t.urgency === 'CRITICAL').length,
      inProgress: tickets.filter((t) => t.status === 'IN_PROGRESS').length,
    };
  }, [tickets]);

  const filteredTickets = useMemo(() => {
    const q = search.trim().toLowerCase();
    return tickets.filter((ticket) => {
      if (priorityFilter && ticket.priority !== priorityFilter) return false;
      if (urgencyFilter && ticket.urgency !== urgencyFilter) return false;
      if (statusFilter && ticket.status !== statusFilter) return false;
      if (!q) return true;
      return (
        ticket.ticketKey.toLowerCase().includes(q) ||
        ticket.title.toLowerCase().includes(q) ||
        ticket.serviceCategory.toLowerCase().includes(q) ||
        ticket.description.toLowerCase().includes(q)
      );
    });
  }, [tickets, search, priorityFilter, urgencyFilter, statusFilter]);

  const hasFilters = Boolean(search || priorityFilter || urgencyFilter || statusFilter);

  return (
    <div className="space-y-6">
      <div className="flex flex-col justify-between gap-3 sm:flex-row sm:items-center">
        <div>
          <h1 className="text-2xl font-bold text-slate-900">Assigned Support Tickets</h1>
          <p className="mt-0.5 text-sm text-slate-500">
            Review your assigned incidents, calculate deterministic priority, and run AI root-cause analysis.
          </p>
        </div>
        <button
          type="button"
          onClick={() => void loadTickets()}
          className="inline-flex cursor-pointer items-center gap-1.5 self-start rounded-lg border border-slate-300 bg-white px-3.5 py-2 text-xs font-semibold text-slate-700 transition hover:bg-slate-50"
        >
          <RefreshCw className={`h-3.5 w-3.5 ${loading ? 'animate-spin' : ''}`} />
          Refresh
        </button>
      </div>

      {/* KPI Summary Cards */}
      <div className="grid grid-cols-1 gap-4 sm:grid-cols-2 lg:grid-cols-4">
        <StatCard label="Total Assigned" value={stats.total} accent="slate" icon={<Inbox className="h-5 w-5" />} />
        <StatCard
          label="P1 Critical"
          value={stats.p1Critical}
          accent="red"
          icon={<Flame className="h-5 w-5" />}
        />
        <StatCard
          label="High Urgency"
          value={stats.highUrgency}
          accent="amber"
          icon={<AlertTriangle className="h-5 w-5" />}
        />
        <StatCard
          label="In Progress"
          value={stats.inProgress}
          accent="indigo"
          icon={<Clock className="h-5 w-5" />}
        />
      </div>

      {/* Search & Filters */}
      <div className="rounded-xl border border-slate-200 bg-white p-4 shadow-xs">
        <div className="grid grid-cols-1 gap-3 md:grid-cols-12">
          <div className="relative md:col-span-5">
            <Search className="absolute top-2.5 left-3 h-4 w-4 text-slate-400" />
            <input
              type="text"
              value={search}
              onChange={(e) => setSearch(e.target.value)}
              placeholder="Search by key, title, category, or description..."
              className="w-full rounded-lg border border-slate-300 py-2 pr-3 pl-9 text-sm text-slate-900 outline-none focus:border-slate-900 focus:ring-1 focus:ring-slate-900"
            />
          </div>

          <select
            value={priorityFilter}
            onChange={(e) => setPriorityFilter(e.target.value as Priority | '')}
            className="rounded-lg border border-slate-300 bg-white px-3 py-2 text-sm text-slate-700 outline-none focus:border-slate-900 md:col-span-2"
          >
            <option value="">All Priorities</option>
            <option value="P1">P1 - Critical</option>
            <option value="P2">P2 - High</option>
            <option value="P3">P3 - Medium</option>
            <option value="P4">P4 - Low</option>
          </select>

          <select
            value={urgencyFilter}
            onChange={(e) => setUrgencyFilter(e.target.value as Urgency | '')}
            className="rounded-lg border border-slate-300 bg-white px-3 py-2 text-sm text-slate-700 outline-none focus:border-slate-900 md:col-span-2"
          >
            <option value="">All Urgencies</option>
            <option value="CRITICAL">Critical</option>
            <option value="HIGH">High</option>
            <option value="MEDIUM">Medium</option>
            <option value="LOW">Low</option>
          </select>

          <select
            value={statusFilter}
            onChange={(e) => setStatusFilter(e.target.value as TicketStatus | '')}
            className="rounded-lg border border-slate-300 bg-white px-3 py-2 text-sm text-slate-700 outline-none focus:border-slate-900 md:col-span-2"
          >
            <option value="">All Statuses</option>
            <option value="OPEN">Open</option>
            <option value="IN_PROGRESS">In Progress</option>
            <option value="RESOLVED">Resolved</option>
            <option value="CLOSED">Closed</option>
          </select>

          <button
            type="button"
            disabled={!hasFilters}
            onClick={() => {
              setSearch('');
              setPriorityFilter('');
              setUrgencyFilter('');
              setStatusFilter('');
            }}
            className="cursor-pointer rounded-lg border border-slate-300 bg-slate-50 px-3 py-2 text-xs font-semibold text-slate-700 transition hover:bg-slate-100 disabled:cursor-not-allowed disabled:opacity-40 md:col-span-1"
          >
            Clear
          </button>
        </div>
      </div>

      {/* Error Banner */}
      {error && (
        <div className="flex items-start gap-2 rounded-xl border border-red-200 bg-red-50 px-4 py-3 text-sm text-red-700">
          <AlertCircle className="mt-0.5 h-4 w-4 shrink-0" />
          <span>{error}</span>
        </div>
      )}

      {/* Tickets Table */}
      <div className="overflow-hidden rounded-xl border border-slate-200 bg-white shadow-xs">
        {loading ? (
          <div className="flex items-center justify-center gap-2 py-16 text-sm text-slate-500">
            <Loader2 className="h-5 w-5 animate-spin" />
            Loading assigned tickets...
          </div>
        ) : filteredTickets.length === 0 ? (
          <div className="py-16 text-center">
            <p className="text-sm font-medium text-slate-700">No tickets match your current filters.</p>
            <p className="mt-1 text-xs text-slate-500">Try clearing the search query or filter selections.</p>
          </div>
        ) : (
          <div className="overflow-x-auto">
            <table className="min-w-full divide-y divide-slate-200 text-left text-sm">
              <thead className="bg-slate-50 text-xs font-semibold tracking-wider text-slate-500 uppercase">
                <tr>
                  <th className="px-4 py-3">Ticket</th>
                  <th className="px-4 py-3">Category</th>
                  <th className="px-4 py-3">Impact / Urgency</th>
                  <th className="px-4 py-3">Priority</th>
                  <th className="px-4 py-3">Status</th>
                  <th className="px-4 py-3">Analysis</th>
                  <th className="px-4 py-3 text-right">Action</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-100">
                {filteredTickets.map((ticket) => (
                  <tr key={ticket.id} className="transition hover:bg-slate-50/80">
                    <td className="px-4 py-3.5">
                      <p className="font-mono text-xs font-semibold text-slate-500">{ticket.ticketKey}</p>
                      <p className="mt-0.5 font-medium text-slate-900">{ticket.title}</p>
                    </td>
                    <td className="px-4 py-3.5 text-xs text-slate-600">{ticket.serviceCategory}</td>
                    <td className="px-4 py-3.5 text-xs text-slate-600">
                      <span className="block font-medium text-slate-700">{IMPACT_LABELS[ticket.impact]}</span>
                      <span className="text-slate-500">{URGENCY_LABELS[ticket.urgency]} urgency</span>
                    </td>
                    <td className="px-4 py-3.5">
                      <PriorityBadge priority={ticket.priority} />
                    </td>
                    <td className="px-4 py-3.5">
                      <StatusBadge status={ticket.status} />
                    </td>
                    <td className="px-4 py-3.5">
                      {ticket.hasSavedAnalysis ? (
                        <span className="inline-flex items-center gap-1 text-xs font-medium text-emerald-700">
                          <CheckCircle2 className="h-3.5 w-3.5" />
                          Saved
                        </span>
                      ) : (
                        <span className="text-xs text-slate-400">Pending</span>
                      )}
                    </td>
                    <td className="px-4 py-3.5 text-right">
                      <button
                        type="button"
                        onClick={() => onOpenTicket(ticket.id)}
                        className="inline-flex cursor-pointer items-center gap-1.5 rounded-lg bg-slate-900 px-3 py-1.5 text-xs font-semibold text-white transition hover:bg-slate-800"
                      >
                        Open &amp; Analyze
                        <ArrowRight className="h-3.5 w-3.5" />
                      </button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>
    </div>
  );
}
