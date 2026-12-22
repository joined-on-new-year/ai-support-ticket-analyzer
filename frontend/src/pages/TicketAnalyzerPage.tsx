import { useEffect, useState } from 'react';
import {
  AlertCircle,
  ArrowLeft,
  CheckCircle2,
  Loader2,
  RotateCcw,
  Sparkles,
} from 'lucide-react';
import {
  analyzeTicket,
  extractErrorMessage,
  fetchSavedAnalysis,
  fetchTicketById,
  resetTicketAnalysis,
  saveTicketAnalysis,
} from '../api/client';
import { AnalysisResultsPanel } from '../components/AnalysisResultsPanel';
import { PriorityBadge } from '../components/PriorityBadge';
import { StatusBadge } from '../components/StatusBadge';
import type { AnalysisRequest, AnalysisResponse, Impact, Ticket, Urgency } from '../types/ticket';
import { IMPACT_LABELS, previewMatrixPriority, URGENCY_LABELS } from '../utils/labels';

interface TicketAnalyzerPageProps {
  ticketId: number;
  onBack: () => void;
}

export function TicketAnalyzerPage({ ticketId, onBack }: TicketAnalyzerPageProps) {
  const [ticket, setTicket] = useState<Ticket | null>(null);
  const [form, setForm] = useState<AnalysisRequest>({
    title: '',
    description: '',
    serviceCategory: '',
    impact: 'INDIVIDUAL_USER',
    urgency: 'LOW',
    errorMessage: '',
  });
  const [analysis, setAnalysis] = useState<AnalysisResponse | null>(null);

  const [loading, setLoading] = useState(true);
  const [analyzing, setAnalyzing] = useState(false);
  const [saving, setSaving] = useState(false);
  const [resetting, setResetting] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [notice, setNotice] = useState<string | null>(null);

  useEffect(() => {
    const load = async () => {
      setLoading(true);
      setError(null);
      setNotice(null);
      try {
        const [ticketData, savedAnalysis] = await Promise.all([
          fetchTicketById(ticketId),
          fetchSavedAnalysis(ticketId),
        ]);
        setTicket(ticketData);
        setForm({
          title: ticketData.title,
          description: ticketData.description,
          serviceCategory: ticketData.serviceCategory,
          impact: ticketData.impact,
          urgency: ticketData.urgency,
          errorMessage: ticketData.errorMessage || '',
        });
        setAnalysis(savedAnalysis);
      } catch (err) {
        setError(extractErrorMessage(err));
      } finally {
        setLoading(false);
      }
    };
    void load();
  }, [ticketId]);

  const handleAnalyze = async () => {
    setError(null);
    setNotice(null);
    setAnalyzing(true);
    try {
      const result = await analyzeTicket(ticketId, form);
      setAnalysis(result);
      setNotice('AI analysis generated. Review the results and click "Save Ticket & AI Analysis" to persist.');
    } catch (err) {
      setError(extractErrorMessage(err));
    } finally {
      setAnalyzing(false);
    }
  };

  const handleSave = async () => {
    setError(null);
    setNotice(null);
    setSaving(true);
    try {
      const saved = await saveTicketAnalysis(ticketId, form);
      setAnalysis(saved);
      const updatedTicket = await fetchTicketById(ticketId);
      setTicket(updatedTicket);
      setNotice('Ticket updates and AI analysis saved successfully.');
    } catch (err) {
      setError(extractErrorMessage(err));
    } finally {
      setSaving(false);
    }
  };

  const handleReset = async () => {
    setError(null);
    setNotice(null);
    setResetting(true);
    try {
      if (ticket?.hasSavedAnalysis) {
        await resetTicketAnalysis(ticketId);
        const refreshed = await fetchTicketById(ticketId);
        setTicket(refreshed);
        setForm({
          title: refreshed.title,
          description: refreshed.description,
          serviceCategory: refreshed.serviceCategory,
          impact: refreshed.impact,
          urgency: refreshed.urgency,
          errorMessage: refreshed.errorMessage || '',
        });
      }
      setAnalysis(null);
      setNotice('Generated analysis cleared. Original ticket record remains intact.');
    } catch (err) {
      setError(extractErrorMessage(err));
    } finally {
      setResetting(false);
    }
  };

  if (loading) {
    return (
      <div className="flex items-center justify-center gap-2 py-24 text-sm text-slate-500">
        <Loader2 className="h-5 w-5 animate-spin" />
        Loading ticket details...
      </div>
    );
  }

  if (!ticket) {
    return (
      <div className="space-y-4">
        <button
          type="button"
          onClick={onBack}
          className="inline-flex cursor-pointer items-center gap-1.5 text-sm font-medium text-slate-600 hover:text-slate-900"
        >
          <ArrowLeft className="h-4 w-4" />
          Back to Dashboard
        </button>
        <div className="rounded-xl border border-red-200 bg-red-50 p-4 text-sm text-red-700">
          {error || 'Ticket could not be loaded.'}
        </div>
      </div>
    );
  }

  const matrixPreview = previewMatrixPriority(form.impact, form.urgency);

  return (
    <div className="space-y-5">
      {/* Top Bar */}
      <div className="flex flex-wrap items-center justify-between gap-3">
        <button
          type="button"
          onClick={onBack}
          className="inline-flex cursor-pointer items-center gap-1.5 rounded-lg border border-slate-300 bg-white px-3 py-1.5 text-xs font-semibold text-slate-700 transition hover:bg-slate-50"
        >
          <ArrowLeft className="h-3.5 w-3.5" />
          Back to Assigned Tickets
        </button>

        <div className="flex items-center gap-2">
          <span className="font-mono text-xs font-bold text-slate-500">{ticket.ticketKey}</span>
          <PriorityBadge priority={ticket.priority} />
          <StatusBadge status={ticket.status} />
        </div>
      </div>

      {/* Feedback Banners */}
      {error && (
        <div className="flex items-start gap-2 rounded-xl border border-red-200 bg-red-50 px-4 py-3 text-sm text-red-700">
          <AlertCircle className="mt-0.5 h-4 w-4 shrink-0" />
          <span>{error}</span>
        </div>
      )}
      {notice && (
        <div className="flex items-start gap-2 rounded-xl border border-emerald-200 bg-emerald-50 px-4 py-3 text-sm text-emerald-800">
          <CheckCircle2 className="mt-0.5 h-4 w-4 shrink-0" />
          <span>{notice}</span>
        </div>
      )}

      {/* Main Split View: Screen 2 (Form) + Screen 3 (AI Results) */}
      <div className="grid grid-cols-1 gap-6 lg:grid-cols-12">
        {/* Screen 2: Ticket Form */}
        <section className="space-y-4 rounded-xl border border-slate-200 bg-white p-6 shadow-xs lg:col-span-5">
          <div className="border-b border-slate-100 pb-3">
            <h1 className="text-base font-bold text-slate-900">AI Support Ticket Analyzer</h1>
            <p className="mt-0.5 text-xs text-slate-500">
              Review or refine ticket fields before submitting for AI analysis.
            </p>
          </div>

          <div className="space-y-3.5">
            <div>
              <label className="mb-1 block text-xs font-semibold text-slate-700">Ticket Title</label>
              <input
                type="text"
                value={form.title}
                onChange={(e) => setForm((prev) => ({ ...prev, title: e.target.value }))}
                className="w-full rounded-lg border border-slate-300 px-3 py-2 text-sm text-slate-900 outline-none focus:border-slate-900 focus:ring-1 focus:ring-slate-900"
              />
            </div>

            <div>
              <label className="mb-1 block text-xs font-semibold text-slate-700">Service / Category</label>
              <input
                type="text"
                value={form.serviceCategory}
                onChange={(e) => setForm((prev) => ({ ...prev, serviceCategory: e.target.value }))}
                className="w-full rounded-lg border border-slate-300 px-3 py-2 text-sm text-slate-900 outline-none focus:border-slate-900 focus:ring-1 focus:ring-slate-900"
              />
            </div>

            <div className="grid grid-cols-1 gap-3 sm:grid-cols-2">
              <div>
                <label className="mb-1 block text-xs font-semibold text-slate-700">Impact</label>
                <select
                  value={form.impact}
                  onChange={(e) => setForm((prev) => ({ ...prev, impact: e.target.value as Impact }))}
                  className="w-full rounded-lg border border-slate-300 bg-white px-3 py-2 text-sm text-slate-800 outline-none focus:border-slate-900"
                >
                  {(Object.keys(IMPACT_LABELS) as Impact[]).map((impact) => (
                    <option key={impact} value={impact}>
                      {IMPACT_LABELS[impact]}
                    </option>
                  ))}
                </select>
              </div>

              <div>
                <label className="mb-1 block text-xs font-semibold text-slate-700">Urgency</label>
                <select
                  value={form.urgency}
                  onChange={(e) => setForm((prev) => ({ ...prev, urgency: e.target.value as Urgency }))}
                  className="w-full rounded-lg border border-slate-300 bg-white px-3 py-2 text-sm text-slate-800 outline-none focus:border-slate-900"
                >
                  {(Object.keys(URGENCY_LABELS) as Urgency[]).map((urgency) => (
                    <option key={urgency} value={urgency}>
                      {URGENCY_LABELS[urgency]}
                    </option>
                  ))}
                </select>
              </div>
            </div>

            <div className="flex items-center justify-between rounded-lg border border-slate-200 bg-slate-50 px-3 py-2">
              <span className="text-xs font-medium text-slate-600">
                Deterministic Priority Matrix Preview
              </span>
              <PriorityBadge priority={matrixPreview} />
            </div>

            <div>
              <label className="mb-1 block text-xs font-semibold text-slate-700">Description</label>
              <textarea
                rows={4}
                value={form.description}
                onChange={(e) => setForm((prev) => ({ ...prev, description: e.target.value }))}
                className="w-full rounded-lg border border-slate-300 px-3 py-2 text-sm text-slate-900 outline-none focus:border-slate-900 focus:ring-1 focus:ring-slate-900"
              />
            </div>

            <div>
              <label className="mb-1 block text-xs font-semibold text-slate-700">Error Message</label>
              <textarea
                rows={3}
                value={form.errorMessage}
                onChange={(e) => setForm((prev) => ({ ...prev, errorMessage: e.target.value }))}
                placeholder="Optional stack trace, HTTP status, or log snippet..."
                className="w-full rounded-lg border border-slate-300 bg-slate-50 px-3 py-2 font-mono text-xs text-slate-800 outline-none focus:border-slate-900 focus:bg-white focus:ring-1 focus:ring-slate-900"
              />
            </div>
          </div>

          <div className="flex flex-wrap gap-2.5 border-t border-slate-100 pt-4">
            <button
              type="button"
              disabled={analyzing}
              onClick={() => void handleAnalyze()}
              className="inline-flex flex-1 cursor-pointer items-center justify-center gap-1.5 rounded-lg bg-slate-900 px-4 py-2.5 text-sm font-semibold text-white transition hover:bg-slate-800 disabled:opacity-60"
            >
              {analyzing ? (
                <Loader2 className="h-4 w-4 animate-spin" />
              ) : (
                <Sparkles className="h-4 w-4" />
              )}
              {analyzing ? 'Analyzing...' : 'Analyze Ticket'}
            </button>

            <button
              type="button"
              disabled={resetting || (!analysis && !ticket.hasSavedAnalysis)}
              onClick={() => void handleReset()}
              className="inline-flex cursor-pointer items-center justify-center gap-1.5 rounded-lg border border-slate-300 bg-white px-4 py-2.5 text-sm font-semibold text-slate-700 transition hover:bg-slate-50 disabled:cursor-not-allowed disabled:opacity-40"
            >
              <RotateCcw className="h-4 w-4" />
              Reset Analysis
            </button>
          </div>
        </section>

        {/* Screen 3: Results Panel */}
        <section className="lg:col-span-7">
          <AnalysisResultsPanel
            analysis={analysis}
            analyzing={analyzing}
            saving={saving}
            onSave={() => void handleSave()}
          />
        </section>
      </div>
    </div>
  );
}
