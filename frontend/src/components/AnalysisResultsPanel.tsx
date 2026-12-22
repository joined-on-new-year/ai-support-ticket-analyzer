import {
  CheckCircle2,
  Cpu,
  ListChecks,
  Loader2,
  Save,
  ShieldAlert,
  Sparkles,
} from 'lucide-react';
import { PriorityBadge } from './PriorityBadge';
import type { AnalysisResponse } from '../types/ticket';
import { formatRelativeDate } from '../utils/labels';

interface AnalysisResultsPanelProps {
  analysis: AnalysisResponse | null;
  analyzing: boolean;
  saving: boolean;
  onSave: () => void;
}

const LIKELIHOOD_STYLE: Record<string, string> = {
  high: 'bg-red-50 text-red-700 border-red-200',
  medium: 'bg-amber-50 text-amber-700 border-amber-200',
  low: 'bg-slate-100 text-slate-600 border-slate-200',
};

export function AnalysisResultsPanel({
  analysis,
  analyzing,
  saving,
  onSave,
}: AnalysisResultsPanelProps) {
  if (analyzing) {
    return (
      <div className="flex h-full min-h-[420px] flex-col items-center justify-center rounded-xl border border-slate-200 bg-white p-8 text-center shadow-xs">
        <Loader2 className="h-8 w-8 animate-spin text-slate-700" />
        <p className="mt-3 text-sm font-semibold text-slate-800">Running AI Root-Cause Analysis...</p>
        <p className="mt-1 text-xs text-slate-500">
          Constructing structured prompt, parsing response, and validating priority matrix.
        </p>
      </div>
    );
  }

  if (!analysis) {
    return (
      <div className="flex h-full min-h-[420px] flex-col items-center justify-center rounded-xl border border-dashed border-slate-300 bg-white p-8 text-center">
        <div className="flex h-12 w-12 items-center justify-center rounded-full bg-slate-100 text-slate-500">
          <Sparkles className="h-6 w-6" />
        </div>
        <h3 className="mt-4 text-sm font-semibold text-slate-800">No AI Analysis Yet</h3>
        <p className="mt-1 max-w-sm text-xs text-slate-500">
          Review the ticket details on the left and click <strong>Analyze Ticket</strong> to generate probable
          root causes, confidence score, and recommended actions.
        </p>
      </div>
    );
  }

  const prioritiesMatch = analysis.suggestedPriority === analysis.calculatedPriority;

  return (
    <div className="space-y-5 rounded-xl border border-slate-200 bg-white p-6 shadow-xs">
      {/* Header */}
      <div className="flex flex-wrap items-start justify-between gap-3 border-b border-slate-100 pb-4">
        <div>
          <div className="flex items-center gap-2">
            <h2 className="text-base font-bold text-slate-900">AI Analysis Results</h2>
            {analysis.saved ? (
              <span className="inline-flex items-center gap-1 rounded-full border border-emerald-200 bg-emerald-50 px-2 py-0.5 text-[11px] font-semibold text-emerald-700">
                <CheckCircle2 className="h-3 w-3" />
                Saved
              </span>
            ) : (
              <span className="inline-flex items-center rounded-full border border-amber-200 bg-amber-50 px-2 py-0.5 text-[11px] font-semibold text-amber-700">
                Unsaved Preview
              </span>
            )}
          </div>
          <p className="mt-1 flex items-center gap-1.5 text-xs text-slate-500">
            <Cpu className="h-3.5 w-3.5" />
            Provider: <strong className="text-slate-700">{analysis.providerUsed}</strong> · Model:{' '}
            <strong className="text-slate-700">{analysis.modelUsed}</strong> ·{' '}
            {formatRelativeDate(analysis.analyzedAt)}
          </p>
        </div>

        <button
          type="button"
          disabled={saving}
          onClick={onSave}
          className="inline-flex cursor-pointer items-center gap-1.5 rounded-lg bg-emerald-600 px-3.5 py-2 text-xs font-semibold text-white transition hover:bg-emerald-700 disabled:opacity-60"
        >
          {saving ? <Loader2 className="h-3.5 w-3.5 animate-spin" /> : <Save className="h-3.5 w-3.5" />}
          {saving ? 'Saving...' : 'Save Ticket & AI Analysis'}
        </button>
      </div>

      {/* Category, Priority Comparison & Confidence */}
      <div className="grid grid-cols-1 gap-3 sm:grid-cols-3">
        <div className="rounded-lg border border-slate-200 bg-slate-50 p-3">
          <p className="text-[11px] font-semibold tracking-wide text-slate-500 uppercase">Category</p>
          <p className="mt-1 text-sm font-semibold text-slate-900">{analysis.category}</p>
        </div>

        <div className="rounded-lg border border-slate-200 bg-slate-50 p-3">
          <p className="text-[11px] font-semibold tracking-wide text-slate-500 uppercase">
            AI Suggested vs Matrix
          </p>
          <div className="mt-1.5 flex items-center gap-2">
            <span className="text-[11px] text-slate-500">AI:</span>
            <PriorityBadge priority={analysis.suggestedPriority} />
            <span className="text-[11px] text-slate-500">System:</span>
            <PriorityBadge priority={analysis.calculatedPriority} />
          </div>
          {!prioritiesMatch && (
            <p className="mt-1 text-[10px] font-medium text-amber-700">
              System matrix overrides AI suggestion.
            </p>
          )}
        </div>

        <div className="rounded-lg border border-slate-200 bg-slate-50 p-3">
          <div className="flex items-center justify-between">
            <p className="text-[11px] font-semibold tracking-wide text-slate-500 uppercase">Confidence</p>
            <span className="text-sm font-bold text-slate-900">{analysis.confidencePercentage}%</span>
          </div>
          <div className="mt-2 h-2 w-full overflow-hidden rounded-full bg-slate-200">
            <div
              className="h-full rounded-full bg-slate-900 transition-all"
              style={{ width: `${Math.min(100, Math.max(0, analysis.confidencePercentage))}%` }}
            />
          </div>
        </div>
      </div>

      {/* Summary */}
      <div>
        <h3 className="text-xs font-semibold tracking-wide text-slate-500 uppercase">Ticket Summary</h3>
        <p className="mt-1.5 rounded-lg border border-slate-100 bg-slate-50/70 p-3 text-sm leading-relaxed text-slate-700">
          {analysis.summary}
        </p>
      </div>

      {/* Probable Root Causes */}
      <div>
        <h3 className="flex items-center gap-1.5 text-xs font-semibold tracking-wide text-slate-500 uppercase">
          <ShieldAlert className="h-3.5 w-3.5" />
          Probable Root Causes
        </h3>
        <div className="mt-2 space-y-2.5">
          {analysis.probableRootCauses.map((item, idx) => {
            const style =
              LIKELIHOOD_STYLE[item.likelihood.toLowerCase()] ??
              'bg-slate-100 text-slate-700 border-slate-200';
            return (
              <div key={`${item.cause}-${idx}`} className="rounded-lg border border-slate-200 p-3">
                <div className="flex items-start justify-between gap-2">
                  <p className="text-sm font-semibold text-slate-900">{item.cause}</p>
                  <span className={`shrink-0 rounded-full border px-2 py-0.5 text-[11px] font-semibold ${style}`}>
                    {item.likelihood}
                  </span>
                </div>
                {item.explanation && (
                  <p className="mt-1 text-xs leading-relaxed text-slate-600">{item.explanation}</p>
                )}
              </div>
            );
          })}
        </div>
      </div>

      {/* Recommended Actions */}
      <div>
        <h3 className="flex items-center gap-1.5 text-xs font-semibold tracking-wide text-slate-500 uppercase">
          <ListChecks className="h-3.5 w-3.5" />
          Recommended Actions
        </h3>
        <ul className="mt-2 space-y-2">
          {analysis.recommendedActions.map((action, idx) => (
            <li
              key={`${action}-${idx}`}
              className="flex items-start gap-2.5 rounded-lg border border-slate-100 bg-slate-50/70 px-3 py-2 text-xs leading-relaxed text-slate-700"
            >
              <span className="mt-0.5 flex h-5 w-5 shrink-0 items-center justify-center rounded-full bg-slate-900 text-[10px] font-bold text-white">
                {idx + 1}
              </span>
              <span>{action}</span>
            </li>
          ))}
        </ul>
      </div>
    </div>
  );
}
