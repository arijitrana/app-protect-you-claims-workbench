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

export type ClaimDetail = {
  id: number;
  claimNumber: string;
  status: ClaimStatus;
  priority: ClaimPriority;
  /** Where the claim can go next. Empty when it is closed. */
  nextStatuses: ClaimStatus[];
  incidentDate: string;
  reportedDate: string;
  dueDate: string;
  overdue: boolean;
  incidentLocation: string | null;
  description: string;
  currency: string;
  reserveAmount: number;
  paidAmount: number;
  outstandingAmount: number;
  adjusterName: string | null;
  claimant: {
    name: string;
    email: string | null;
    phone: string | null;
    /** False for a third party claiming against someone else's policy. */
    policyHolder: boolean;
  };
  policy: {
    policyNumber: string;
    policyType: PolicyType;
    market: string;
    currency: string;
    coverageLimit: number;
    startDate: string;
    endDate: string;
    holderName: string;
    holderEmail: string;
    holderPhone: string | null;
  };
  updatedOn: string;
  /** Sent back with an update, so a change based on old data can be rejected. */
  version: number;
}

export type ClaimEventType = 'CLAIM_CREATED' | 'STATUS_CHANGED' | 'RESERVE_CHANGED' | 'ASSIGNED' | 'DOCUMENT_ADDED'

export type ClaimEvent = {
  id: number;
  eventType: ClaimEventType;
  oldValue: string | null;
  newValue: string | null;
  reason: string | null;
  createdByName: string;
  createdOn: string;
}

export type ClaimDocument = {
  id: number;
  fileName: string;
  contentType: string;
  fileSize: number;
  createdByName: string;
  createdOn: string;
}

export type Repairer = {
  id: number;
  name: string;
  email: string;
  phone: string | null;
}

export type MessageStatus = 'PENDING' | 'SENT' | 'FAILED'

export type RepairerMessage = {
  id: number;
  repairerName: string;
  messageText: string;
  status: MessageStatus;
  retryCount: number;
  sentOn: string | null;
  createdByName: string;
  createdOn: string;
}
