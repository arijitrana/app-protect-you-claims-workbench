import { useEffect, useState } from 'react'
import { Button, MenuItem, TextField, ToggleButton, ToggleButtonGroup } from '@mui/material'
import type { ClaimQuery } from './claimQuery'
import { MARKET_LABELS, POLICY_TYPE_LABELS, STATUS_LABELS } from '../../utils/labels'

const SEARCH_DELAY_MS = 400

interface ClaimFiltersProps {
  query: ClaimQuery
  onChange: (changes: Partial<ClaimQuery>) => void
}

interface FilterSelectProps {
  label: string
  value: string
  options: Record<string, string>
  onChange: (value: string) => void
}

const FilterSelect: React.FC<FilterSelectProps> = ({ label, value, options, onChange }) => (
  <TextField
    select
    size="small"
    label={label}
    value={value in options ? value : ''}
    onChange={event => onChange(event.target.value)}
    className="filter-select"
  >
    <MenuItem value="">All</MenuItem>
    {Object.entries(options).map(([key, text]) => <MenuItem key={key} value={key}>{text}</MenuItem>)}
  </TextField>
)

const ClaimFilters: React.FC<ClaimFiltersProps> = ({ query, onChange }) => {
  const [searchText, setSearchText] = useState(query.search)

  // Wait until the user stops typing before searching
  useEffect(() => {
    const search = searchText.trim()
    if (search === query.search) {
      return
    }
    const timer = setTimeout(() => onChange({ search }), SEARCH_DELAY_MS)
    return () => clearTimeout(timer)
  }, [searchText, query.search, onChange])

  const hasFilters = !!(searchText || query.status || query.market || query.policyType)

  const clearFilters = () => {
    setSearchText('')
    onChange({ search: '', status: '', market: '', policyType: '' })
  }

  return (
    <div className="claim-filters">
      <ToggleButtonGroup
        exclusive
        size="small"
        color="primary"
        aria-label="Whose claims to show"
        value={query.mine ? 'mine' : 'all'}
        onChange={(_, value) => value && onChange({ mine: value === 'mine' })}
      >
        <ToggleButton value="mine">My claims</ToggleButton>
        <ToggleButton value="all">All claims</ToggleButton>
      </ToggleButtonGroup>
      <TextField
        size="small"
        type="search"
        label="Claim no. or claimant"
        value={searchText}
        onChange={event => setSearchText(event.target.value)}
        className="filter-search"
      />
      <FilterSelect label="Status" value={query.status} options={STATUS_LABELS} onChange={status => onChange({ status })} />
      <FilterSelect label="Market" value={query.market} options={MARKET_LABELS} onChange={market => onChange({ market })} />
      <FilterSelect label="Type" value={query.policyType} options={POLICY_TYPE_LABELS} onChange={policyType => onChange({ policyType })} />
      {hasFilters && <Button onClick={clearFilters}>Clear filters</Button>}
    </div>
  )
}

export default ClaimFilters
