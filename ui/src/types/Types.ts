export type User = {
  id: number;
  email: string;
  firstName: string;
  lastName: string;
  role: string;
}

export type ClaimStatus =
  'NEW' | 'UNDER_REVIEW' | 'AWAITING_INFO' | 'APPROVED' | 'REJECTED' | 'SETTLED' | 'CLOSED'

export type ClaimPriority = 'HIGH' | 'MEDIUM' | 'LOW'

export type PolicyType = 'MOTOR' | 'PROPERTY'

export type ClaimListItem = {
  id: number;
  claimNumber: string;
  claimantName: string;
  policyType: PolicyType;
  market: string;
  status: ClaimStatus;
  priority: ClaimPriority;
  dueDate: string;
  overdue: boolean;
  currency: string;
  outstandingAmount: number;
  adjusterName: string | null;
}

export type Page<T> = {
  content: T[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
}

export type WorkloadSummary = {
  openClaims: number;
  overdueClaims: number;
  /** One total per currency. They cannot be added together. */
  outstanding: { currency: string; amount: number }[];
}
