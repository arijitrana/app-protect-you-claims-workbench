import { format, parseISO } from 'date-fns'
import {
  Chip, LinearProgress, Paper, Table, TableBody, TableCell, TableContainer, TableHead, TablePagination, TableRow,
  TableSortLabel,
} from '@mui/material'
import type { ClaimListItem, ClaimPriority, ClaimStatus, Page } from '../../types/Types'
import { formatMoney } from './formatMoney'
import { PAGE_SIZES, type ClaimQuery, type SortField } from './claimQuery'
import { POLICY_TYPE_LABELS, PRIORITY_LABELS, STATUS_LABELS } from './labels'

interface ClaimsTableProps {
  /** Null until the first page has loaded. */
  claims: Page<ClaimListItem> | null
  loading: boolean
  query: ClaimQuery
  onChange: (changes: Partial<ClaimQuery>) => void
}

type Column = { label: string; sortField?: SortField; align?: 'right' }

const COLUMNS: Column[] = [
  { label: 'Claim no.', sortField: 'claimNumber' },
  { label: 'Claimant' },
  { label: 'Type' },
  { label: 'Market' },
  { label: 'Status', sortField: 'status' },
  { label: 'Priority' },
  { label: 'Due date', sortField: 'dueDate' },
  { label: 'Outstanding', align: 'right' },
  { label: 'Adjuster' },
]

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

const ClaimsTable: React.FC<ClaimsTableProps> = ({ claims, loading, query, onChange }) => {
  // Each click moves on: ascending, descending, then back to most urgent first
  const handleSort = (field: SortField) => {
    if (query.sort?.field !== field) {
      onChange({ sort: { field, direction: 'asc' } })
    } else if (query.sort.direction === 'asc') {
      onChange({ sort: { field, direction: 'desc' } })
    } else {
      onChange({ sort: null })
    }
  }

  return (
    <Paper className="claims-table" aria-busy={loading}>
      <div className="claims-progress">{loading && <LinearProgress aria-label="Loading claims" />}</div>
      <TableContainer>
        <Table size="small">
          <TableHead>
            <TableRow>
              {COLUMNS.map(({ label, sortField, align }) => {
                const direction = sortField && query.sort?.field === sortField ? query.sort.direction : undefined
                return (
                  <TableCell key={label} align={align} sortDirection={direction ?? false}>
                    {sortField
                      ? <TableSortLabel active={!!direction} direction={direction} onClick={() => handleSort(sortField)}>{label}</TableSortLabel>
                      : label}
                  </TableCell>
                )
              })}
            </TableRow>
          </TableHead>
          <TableBody>
            {claims?.content.map(claim => (
              <TableRow key={claim.id} hover>
                <TableCell className="claim-number">{claim.claimNumber}</TableCell>
                <TableCell>{claim.claimantName}</TableCell>
                <TableCell>{POLICY_TYPE_LABELS[claim.policyType]}</TableCell>
                <TableCell>{claim.market}</TableCell>
                <TableCell><Chip size="small" variant="outlined" label={STATUS_LABELS[claim.status]} color={STATUS_COLORS[claim.status]} /></TableCell>
                <TableCell><Chip size="small" label={PRIORITY_LABELS[claim.priority]} color={PRIORITY_COLORS[claim.priority]} /></TableCell>
                <TableCell className={claim.overdue ? 'overdue' : undefined}>
                  {format(parseISO(claim.dueDate), 'dd MMM yyyy')}
                  {claim.overdue && <span className="overdue-label">Overdue</span>}
                </TableCell>
                <TableCell align="right">{formatMoney(claim.outstandingAmount, claim.currency)}</TableCell>
                <TableCell>{claim.adjusterName ?? <em>Unassigned</em>}</TableCell>
              </TableRow>
            ))}
            {!claims?.content.length &&
              <TableRow>
                <TableCell colSpan={COLUMNS.length} align="center" className="no-claims">
                  {loading ? 'Loading claims...' : 'No claims found. Try changing the filters.'}
                </TableCell>
              </TableRow>
            }
          </TableBody>
        </Table>
      </TableContainer>
      <TablePagination
        component="div"
        count={claims?.totalElements ?? 0}
        page={claims ? Math.min(query.page, Math.max(claims.totalPages - 1, 0)) : 0}
        rowsPerPage={query.size}
        rowsPerPageOptions={PAGE_SIZES}
        onPageChange={(_, page) => onChange({ page })}
        onRowsPerPageChange={event => onChange({ size: Number(event.target.value) })}
      />
    </Paper>
  )
}

export default ClaimsTable
