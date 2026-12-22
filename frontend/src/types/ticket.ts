export type Role = 'AGENT' | 'ADMIN';

export type Impact =
  | 'INDIVIDUAL_USER'
  | 'MULTIPLE_USERS'
  | 'DEPARTMENT'
  | 'ENTERPRISE_WIDE';

export type Urgency = 'LOW' | 'MEDIUM' | 'HIGH' | 'CRITICAL';

export type Priority = 'P1' | 'P2' | 'P3' | 'P4';

export type TicketStatus = 'OPEN' | 'IN_PROGRESS' | 'RESOLVED' | 'CLOSED';

export interface UserSummary {
  id: number;
  username: string;
  fullName: string;
  email: string;
  role: Role;
}

export interface Ticket {
  id: number;
  ticketKey: string;
  title: string;
  description: string;
  serviceCategory: string;
  impact: Impact;
  urgency: Urgency;
  priority: Priority;
  status: TicketStatus;
  errorMessage: string;
  assignedToUsername: string;
  assignedToFullName: string;
  hasSavedAnalysis: boolean;
  createdAt: string;
  updatedAt: string;
}

export interface RootCause {
  cause: string;
  likelihood: string;
  explanation?: string;
}

export interface AnalysisRequest {
  title: string;
  description: string;
  serviceCategory: string;
  impact: Impact;
  urgency: Urgency;
  errorMessage: string;
}

export interface AnalysisResponse {
  id: number | null;
  ticketId: number;
  category: string;
  suggestedPriority: Priority;
  calculatedPriority: Priority;
  confidencePercentage: number;
  summary: string;
  probableRootCauses: RootCause[];
  recommendedActions: string[];
  providerUsed: string;
  modelUsed: string;
  saved: boolean;
  analyzedBy: string;
  analyzedAt: string;
}

export interface ApiError {
  timestamp: string;
  status: number;
  error: string;
  message: string;
  details: Record<string, string>;
}
