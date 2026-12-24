import { Alert, Button, CircularProgress, Paper } from '@mui/material'
import type { ClaimDetail, ClaimEvent, ClaimStatus } from '../../types/Types'
import { formatDateTime } from '../../utils/formatDate'
import { formatMoney } from '../../utils/formatMoney'
import { STATUS_LABELS } from '../../utils/labels'
import { useGet } from '../../utils/useGet'

const describe = ({ eventType, oldValue, newValue }: ClaimEvent, currency: string) => {
  const status = (value: string | null) => STATUS_LABELS[value as ClaimStatus] ?? value
  const money = (value: string | null) => formatMoney(Number(value), currency)

  switch (eventType) {
    case 'CLAIM_CREATED':
      return 'Claim created'
    case 'STATUS_CHANGED':
      return `Status changed from ${status(oldValue)} to ${status(newValue)}`
    case 'RESERVE_CHANGED':
      return `Reserve changed from ${money(oldValue)} to ${money(newValue)}`
    case 'ASSIGNED':
      return oldValue ? `Reassigned from ${oldValue} to ${newValue}` : `Assigned to ${newValue}`
    case 'DOCUMENT_ADDED':
      return `Document added: ${newValue}`
    default:
      return eventType
  }
}

const ClaimTimeline: React.FC<{ claim: ClaimDetail }> = ({ claim }) => {
  const { data: events, loading, retry } = useGet<ClaimEvent[]>(`/api/v1/claims/${claim.id}/events`)

  if (loading) {
    return <div className="claim-loading"><CircularProgress aria-label="Loading timeline" /></div>
  }

  if (!events) {
    return (
      <Alert severity="error" action={<Button color="inherit" size="small" onClick={retry}>Retry</Button>}>
        Unable to load the timeline. Please try again.
      </Alert>
    )
  }

  if (!events.length) {
    return <Alert severity="info">Nothing has happened on this claim yet.</Alert>
  }

  return (
    <Paper component="ol" className="claim-timeline">
      {events.map(event => (
        <li key={event.id}>
          <div className="event-title">{describe(event, claim.currency)}</div>
          {event.reason && <div>{event.reason}</div>}
          <div className="event-meta">{event.createdByName} · <time dateTime={event.createdOn}>{formatDateTime(event.createdOn)}</time></div>
        </li>
      ))}
    </Paper>
  )
}

export default ClaimTimeline
