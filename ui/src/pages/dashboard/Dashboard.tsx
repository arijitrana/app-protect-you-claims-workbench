import { useCallback, useEffect, useMemo, useState } from 'react'
import axios from 'axios'
import { useSearchParams } from 'react-router'
import { Alert, Button, Typography } from '@mui/material'
import type { ClaimListItem, Page } from '../../types/Types'
import ClaimFilters from './ClaimFilters'
import { readQuery, writeQuery, type ClaimQuery } from './claimQuery'
import ClaimsTable from './ClaimsTable'
import SummaryCards from './SummaryCards'

interface LoadResult {
  /** The request this result belongs to. A different current request means it is still loading. */
  key: string
  claims: Page<ClaimListItem> | null
  failed: boolean
}

const searchClaims = async (query: ClaimQuery, signal: AbortSignal) => {
  const { data } = await axios.post<Page<ClaimListItem>>('/api/v1/claims/search', {
    mine: query.mine,
    status: query.status || null,
    market: query.market || null,
    policyType: query.policyType || null,
    search: query.search || null,
  }, {
    params: {
      page: query.page,
      size: query.size,
      sort: query.sort ? `${query.sort.field},${query.sort.direction}` : undefined,
    },
    signal,
  })
  return data
}

const Dashboard: React.FC = () => {
  const [params, setParams] = useSearchParams()
  const query = useMemo(() => readQuery(params), [params])
  const [attempt, setAttempt] = useState(0)
  const [result, setResult] = useState<LoadResult>({ key: '', claims: null, failed: false })
  const key = `${writeQuery(query)}#${attempt}`
  const loading = result.key !== key

  // Any change except turning the page goes back to the first page
  const handleChange = useCallback((changes: Partial<ClaimQuery>) => {
    setParams(writeQuery({ ...query, page: 0, ...changes }), { replace: true })
  }, [query, setParams])

  useEffect(() => {
    // Cancel the previous request, so a slow old response cannot replace a newer one
    const controller = new AbortController()
    searchClaims(query, controller.signal)
      .then(claims => {
        if (claims.totalPages > 0 && query.page >= claims.totalPages) {
          handleChange({ page: claims.totalPages - 1 })
        } else {
          setResult({ key, claims, failed: false })
        }
      })
      .catch(error => {
        if (!axios.isCancel(error)) {
          setResult(previous => ({ key, claims: previous.claims, failed: true }))
        }
      })
    return () => controller.abort()
  }, [key, query, handleChange])

  return (
    <main className="dashboard">
      <Typography variant="h5" component="h1">Claims</Typography>
      <SummaryCards mine={query.mine} />
      <ClaimFilters query={query} onChange={handleChange} />
      {!loading && result.failed
        ? <Alert severity="error" action={<Button color="inherit" size="small" onClick={() => setAttempt(attempt + 1)}>Retry</Button>}>
            Unable to load claims. Please try again.
          </Alert>
        : <ClaimsTable claims={result.claims} loading={loading} query={query} onChange={handleChange} />
      }
    </main>
  )
}

export default Dashboard
