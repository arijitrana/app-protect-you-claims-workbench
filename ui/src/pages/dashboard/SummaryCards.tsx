import { Alert, Button, Card, CardContent, Skeleton, Typography } from '@mui/material'
import type { WorkloadSummary } from '../../types/Types'
import { formatMoney } from '../../utils/formatMoney'
import { useGet } from '../../utils/useGet'

interface SummaryCardsProps {
  /** Only the logged-in user's claims, or everyone's. */
  mine: boolean
}

interface SummaryCardProps {
  title: string
  className?: string
  children: React.ReactNode
}

const SummaryCard: React.FC<SummaryCardProps> = ({ title, className = '', children }) => (
  <Card className={`summary-card ${className}`}>
    <CardContent>
      <Typography variant="body2" component="h2" color="textSecondary">{title}</Typography>
      <div className="summary-value">{children}</div>
    </CardContent>
  </Card>
)

const SummaryCards: React.FC<SummaryCardsProps> = ({ mine }) => {
  const { data: summary, loading, retry } = useGet<WorkloadSummary>(`/api/v1/workload/summary?mine=${mine}`)

  // The table below keeps working even if the summary cannot be loaded
  if (!loading && !summary) {
    return (
      <Alert severity="error" className="summary-error" action={<Button color="inherit" size="small" onClick={retry}>Retry</Button>}>
        Unable to load the summary.
      </Alert>
    )
  }

  return (
    <section className="summary-cards" aria-label="Workload summary" aria-busy={loading}>
      <SummaryCard title="Open claims">
        {summary ? summary.openClaims : <Skeleton width={40} />}
      </SummaryCard>
      <SummaryCard title="Overdue claims" className={summary?.overdueClaims ? 'has-overdue' : ''}>
        {summary ? summary.overdueClaims : <Skeleton width={40} />}
      </SummaryCard>
      <SummaryCard title="Outstanding liability (reserve minus paid)" className="summary-outstanding">
        {!summary && <Skeleton width={160} />}
        {summary?.outstanding.map(({ currency, amount }) => <span key={currency}>{formatMoney(amount, currency)}</span>)}
        {summary?.outstanding.length === 0 && 'None'}
      </SummaryCard>
    </section>
  )
}

export default SummaryCards
