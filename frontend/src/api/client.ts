import axios from 'axios';
import type {
  AnalysisRequest,
  AnalysisResponse,
  Priority,
  Ticket,
  TicketStatus,
  Urgency,
  UserSummary,
} from '../types/ticket';

const API_BASE_URL = import.meta.env.VITE_API_BASE_URL || '/api';
const AUTH_STORAGE_KEY = 'ticket_analyzer_basic_auth';

export const apiClient = axios.create({
  baseURL: API_BASE_URL,
  headers: {
    'Content-Type': 'application/json',
  },
});

export function setAuthHeader(username: string, password: string): string {
  const token = btoa(`${username}:${password}`);
  const header = `Basic ${token}`;
  sessionStorage.setItem(AUTH_STORAGE_KEY, header);
  apiClient.defaults.headers.common.Authorization = header;
  return header;
}

export function restoreAuthHeader(): string | null {
  const stored = sessionStorage.getItem(AUTH_STORAGE_KEY);
  if (stored) {
    apiClient.defaults.headers.common.Authorization = stored;
  }
  return stored;
}

export function clearAuthHeader(): void {
  sessionStorage.removeItem(AUTH_STORAGE_KEY);
  delete apiClient.defaults.headers.common.Authorization;
}

export function extractErrorMessage(err: unknown): string {
  if (axios.isAxiosError(err)) {
    const data = err.response?.data as { message?: string; details?: Record<string, string> } | undefined;
    if (data?.details && Object.keys(data.details).length > 0) {
      return Object.entries(data.details)
        .map(([field, msg]) => `${field}: ${msg}`)
        .join(', ');
    }
    if (data?.message) {
      return data.message;
    }
    return err.message;
  }
  if (err instanceof Error) {
    return err.message;
  }
  return 'An unexpected error occurred.';
}

export async function fetchCurrentUser(): Promise<UserSummary> {
  const { data } = await apiClient.get<UserSummary>('/auth/me');
  return data;
}

export interface TicketFilters {
  search?: string;
  priority?: Priority | '';
  urgency?: Urgency | '';
  status?: TicketStatus | '';
}

export async function fetchAssignedTickets(filters: TicketFilters = {}): Promise<Ticket[]> {
  const params: Record<string, string> = {};
  if (filters.search?.trim()) params.search = filters.search.trim();
  if (filters.priority) params.priority = filters.priority;
  if (filters.urgency) params.urgency = filters.urgency;
  if (filters.status) params.status = filters.status;
  const { data } = await apiClient.get<Ticket[]>('/tickets/assigned', { params });
  return data;
}

export async function fetchTicketById(id: number): Promise<Ticket> {
  const { data } = await apiClient.get<Ticket>(`/tickets/${id}`);
  return data;
}

export async function analyzeTicket(
  ticketId: number,
  payload: AnalysisRequest,
): Promise<AnalysisResponse> {
  const { data } = await apiClient.post<AnalysisResponse>(`/tickets/${ticketId}/analyze`, payload);
  return data;
}

export async function saveTicketAnalysis(
  ticketId: number,
  payload: AnalysisRequest,
): Promise<AnalysisResponse> {
  const { data } = await apiClient.post<AnalysisResponse>(
    `/tickets/${ticketId}/save-analysis`,
    payload,
  );
  return data;
}

export async function fetchSavedAnalysis(ticketId: number): Promise<AnalysisResponse | null> {
  try {
    const { data } = await apiClient.get<AnalysisResponse>(`/tickets/${ticketId}/analysis`);
    return data;
  } catch (err) {
    if (axios.isAxiosError(err) && err.response?.status === 404) {
      return null;
    }
    throw err;
  }
}

export async function resetTicketAnalysis(ticketId: number): Promise<void> {
  await apiClient.delete(`/tickets/${ticketId}/analysis`);
}
