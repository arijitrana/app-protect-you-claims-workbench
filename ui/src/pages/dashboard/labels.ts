import type { ClaimPriority, ClaimStatus, PolicyType } from '../../types/Types'

export const STATUS_LABELS: Record<ClaimStatus, string> = {
  NEW: 'New',
  UNDER_REVIEW: 'Under review',
  AWAITING_INFO: 'Awaiting info',
  APPROVED: 'Approved',
  REJECTED: 'Rejected',
  SETTLED: 'Settled',
  CLOSED: 'Closed',
}

export const PRIORITY_LABELS: Record<ClaimPriority, string> = { HIGH: 'High', MEDIUM: 'Medium', LOW: 'Low' }

export const POLICY_TYPE_LABELS: Record<PolicyType, string> = { MOTOR: 'Motor', PROPERTY: 'Property' }

export const MARKET_LABELS: Record<string, string> = {
  AU: 'Australia',
  HK: 'Hong Kong',
  ID: 'Indonesia',
  MY: 'Malaysia',
  SG: 'Singapore',
  TH: 'Thailand',
}
