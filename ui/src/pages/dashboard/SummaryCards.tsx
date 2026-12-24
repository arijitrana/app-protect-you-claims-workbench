import { useEffect, useState } from 'react'
import axios from 'axios'
import { Alert, Button, Card, CardContent, Skeleton, Typography } from '@mui/material'
import type { WorkloadSummary } from '../../types/Types'
import { formatMoney } from './formatMoney'

interface SummaryCardsProps {
  /** Only the logged-in user's claims, or everyone's. */
  mine: boolean
}

interface LoadResult {
  /** The request this result belongs to. A different current request means it is still loading. */
  key: string
  summary: WorkloadSummary | null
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
  const [attempt, setAttempt] = useState(0)
  const [result, setResult] = useState<LoadResult>({ key: '', summary: null })
  const key = `${mine}#${attempt}`
  const loading = result.key !== key

  useEffect(() => {
    const controller = new AbortController()
    axios.get<WorkloadSummary>('/api/v1/workload/summary', { params: { mine }, signal: controller.signal })
      .then(({ data }) => setResult({ key, summary: data }))
      .catch(error => {
        if (!axios.isCancel(error)) {
          setResult({ key, summary: null })
        }
      })
    return () => controller.abort()
  }, [key, mine])

  // The table below keeps working even if the summary cannot be loaded
  if (!loading && !result.summary) {
    return (
      <Alert severity="error" className="summary-error" action={<Button color="inherit" size="small" onClick={() => setAttempt(attempt + 1)}>Retry</Button>}>
        Unable to load the summary.
      </Alert>
    )
  }

  const summary = loading ? null : result.summary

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
