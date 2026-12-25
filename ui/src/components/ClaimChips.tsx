import { Chip } from '@mui/material'
import type { ClaimPriority, ClaimStatus } from '../types/Types'
import { PRIORITY_LABELS, STATUS_LABELS } from '../utils/labels'

const STATUS_COLORS: Record<ClaimStatus, 'default' | 'info' | 'warning' | 'success' | 'error'> = {
  NEW: 'info',
  UNDER_REVIEW: 'info',
  AWAITING_INFO: 'warning',
  APPROVED: 'success',
  REJECTED: 'error',
  SETTLED: 'default',
  CLOSED: 'default',
}

const PRIORITY_COLORS: Record<ClaimPriority, 'default' | 'warning' | 'error'> = {
  HIGH: 'error',
  MEDIUM: 'warning',
  LOW: 'default',
}

export const StatusChip: React.FC<{ status: ClaimStatus }> = ({ status }) => (
  <Chip size="small" variant="outlined" label={STATUS_LABELS[status]} color={STATUS_COLORS[status]} />
)

export const PriorityChip: React.FC<{ priority: ClaimPriority }> = ({ priority }) => (
  <Chip size="small" label={PRIORITY_LABELS[priority]} color={PRIORITY_COLORS[priority]} />
)
