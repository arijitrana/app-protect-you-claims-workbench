import { Link as RouterLink, useLocation, useNavigate } from 'react-router'
import {
  LinearProgress, Link, Paper, Table, TableBody, TableCell, TableContainer, TableHead, TablePagination, TableRow,
  TableSortLabel,
} from '@mui/material'
import { PriorityChip, StatusChip } from '../../components/ClaimChips'
import type { ClaimListItem, Page } from '../../types/Types'
import { formatDate } from '../../utils/formatDate'
import { formatMoney } from '../../utils/formatMoney'
import { POLICY_TYPE_LABELS } from '../../utils/labels'
import { PAGE_SIZES, type ClaimQuery, type SortField } from './claimQuery'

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

const ClaimsTable: React.FC<ClaimsTableProps> = ({ claims, loading, query, onChange }) => {
  const navigate = useNavigate()
  // Lets the claim page link back to the same filters and page
  const linkState = { claimsSearch: useLocation().search }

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
              <TableRow key={claim.id} hover className="claim-row" onClick={() => navigate(`/claims/${claim.id}`, { state: linkState })}>
                <TableCell className="claim-number">
                  <Link
                    component={RouterLink}
                    to={`/claims/${claim.id}`}
                    state={linkState}
                    underline="hover"
                    onClick={event => event.stopPropagation()}
                  >
                    {claim.claimNumber}
                  </Link>
                </TableCell>
                <TableCell>{claim.claimantName}</TableCell>
                <TableCell>{POLICY_TYPE_LABELS[claim.policyType]}</TableCell>
                <TableCell>{claim.market}</TableCell>
                <TableCell><StatusChip status={claim.status} /></TableCell>
                <TableCell><PriorityChip priority={claim.priority} /></TableCell>
                <TableCell className={claim.overdue ? 'overdue' : undefined}>
                  {formatDate(claim.dueDate)}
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
