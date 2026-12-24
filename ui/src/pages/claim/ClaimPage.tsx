import { useState } from 'react'
import axios from 'axios'
import { Link as RouterLink, useLocation, useParams, useSearchParams } from 'react-router'
import { Alert, Button, CircularProgress, Link, Tab, Tabs, Typography } from '@mui/material'
import { PriorityChip, StatusChip } from '../../components/ClaimChips'
import type { ClaimDetail } from '../../types/Types'
import { formatDate } from '../../utils/formatDate'
import { useGet } from '../../utils/useGet'
import ClaimDocuments from './ClaimDocuments'
import ClaimMessages from './ClaimMessages'
import ClaimOverview from './ClaimOverview'
import ClaimTimeline from './ClaimTimeline'
import StatusDialog from './StatusDialog'

const TABS = ['overview', 'timeline', 'documents', 'messages']

/** An unknown claim, or an id in the address that is not a number. */
const isNotFound = (error: unknown) =>
  axios.isAxiosError(error) && [400, 404].includes(error.response?.status ?? 0)

const ClaimPage: React.FC = () => {
  const { claimId = '' } = useParams()
  const location = useLocation()
  const [params, setParams] = useSearchParams()
  const { data: claim, error, loading, retry, setData } = useGet<ClaimDetail>(`/api/v1/claims/${encodeURIComponent(claimId)}`)
  const [changingStatus, setChangingStatus] = useState(false)
  const requestedTab = params.get('tab') ?? ''
  const tab = TABS.includes(requestedTab) ? requestedTab : TABS[0]

  // Keep the state too: it holds the filters to return to
  const handleTab = (value: string) => {
    setParams(value === 'overview' ? {} : { tab: value }, { replace: true, state: location.state })
  }

  const handleChanged = (changed: ClaimDetail) => {
    setChangingStatus(false)
    setData(changed)
  }

  const handleReload = () => {
    setChangingStatus(false)
    retry()
  }

  return (
    <main className="claim-page">
      <Link component={RouterLink} to={{ pathname: '/', search: location.state?.claimsSearch }}>← Back to claims</Link>

      {loading && <div className="claim-loading"><CircularProgress aria-label="Loading claim" /></div>}

      {!!error && (isNotFound(error)
        ? <Alert severity="warning" className="claim-alert">Claim not found.</Alert>
        : <Alert severity="error" className="claim-alert" action={<Button color="inherit" size="small" onClick={retry}>Retry</Button>}>
          Unable to load the claim. Please try again.
        </Alert>
      )}

      {claim &&
        <>
          <div className="claim-title">
            <Typography variant="h5" component="h1">{claim.claimNumber}</Typography>
            <StatusChip status={claim.status} />
            <PriorityChip priority={claim.priority} />
            <span className={claim.overdue ? 'overdue' : undefined}>
              {claim.overdue ? 'Overdue since' : 'Due'} {formatDate(claim.dueDate)}
            </span>
            {claim.nextStatuses?.length > 0 &&
              <Button variant="contained" className="change-status" onClick={() => setChangingStatus(true)}>Change status</Button>
            }
          </div>
          <Tabs value={tab} onChange={(_, value) => handleTab(value)} variant="scrollable" aria-label="Claim sections">
            <Tab label="Overview" value="overview" id="tab-overview" aria-controls="panel-overview" />
            <Tab label="Timeline" value="timeline" id="tab-timeline" aria-controls="panel-timeline" />
            <Tab label="Documents" value="documents" id="tab-documents" aria-controls="panel-documents" />
            <Tab label="Repairer messages" value="messages" id="tab-messages" aria-controls="panel-messages" />
          </Tabs>
          <div role="tabpanel" id={`panel-${tab}`} aria-labelledby={`tab-${tab}`} className="claim-panel">
            {tab === 'overview' && <ClaimOverview claim={claim} />}
            {tab === 'timeline' && <ClaimTimeline key={claim.version} claim={claim} />}
            {tab === 'documents' && <ClaimDocuments claim={claim} />}
            {tab === 'messages' && <ClaimMessages claim={claim} />}
          </div>
          {changingStatus &&
            <StatusDialog
              claim={claim}
              onClose={() => setChangingStatus(false)}
              onChanged={handleChanged}
              onReload={handleReload}
            />
          }
        </>
      }
    </main>
  )
}

export default ClaimPage
