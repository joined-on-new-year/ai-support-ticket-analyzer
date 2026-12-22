import type { Impact, Priority, TicketStatus, Urgency } from '../types/ticket';

export const IMPACT_LABELS: Record<Impact, string> = {
  INDIVIDUAL_USER: 'Individual user',
  MULTIPLE_USERS: 'Multiple users',
  DEPARTMENT: 'Department',
  ENTERPRISE_WIDE: 'Enterprise-wide',
};

export const URGENCY_LABELS: Record<Urgency, string> = {
  LOW: 'Low',
  MEDIUM: 'Medium',
  HIGH: 'High',
  CRITICAL: 'Critical',
};

export const STATUS_LABELS: Record<TicketStatus, string> = {
  OPEN: 'Open',
  IN_PROGRESS: 'In Progress',
  RESOLVED: 'Resolved',
  CLOSED: 'Closed',
};

export const PRIORITY_LABELS: Record<Priority, string> = {
  P1: 'P1 - Critical',
  P2: 'P2 - High',
  P3: 'P3 - Medium',
  P4: 'P4 - Low',
};

export function previewMatrixPriority(impact: Impact, urgency: Urgency): Priority {
  const matrix: Record<Impact, Record<Urgency, Priority>> = {
    INDIVIDUAL_USER: { LOW: 'P4', MEDIUM: 'P3', HIGH: 'P2', CRITICAL: 'P1' },
    MULTIPLE_USERS: { LOW: 'P3', MEDIUM: 'P3', HIGH: 'P2', CRITICAL: 'P1' },
    DEPARTMENT: { LOW: 'P3', MEDIUM: 'P2', HIGH: 'P1', CRITICAL: 'P1' },
    ENTERPRISE_WIDE: { LOW: 'P2', MEDIUM: 'P1', HIGH: 'P1', CRITICAL: 'P1' },
  };
  return matrix[impact][urgency];
}

export function formatRelativeDate(iso: string): string {
  const date = new Date(iso);
  if (Number.isNaN(date.getTime())) return iso;
  return date.toLocaleString(undefined, {
    month: 'short',
    day: 'numeric',
    hour: '2-digit',
    minute: '2-digit',
  });
}
