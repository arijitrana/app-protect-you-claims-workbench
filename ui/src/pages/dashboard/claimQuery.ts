/** Worklist state kept in the page URL, so a view survives a refresh and can be bookmarked. */
export type SortField = 'claimNumber' | 'status' | 'dueDate'
export type SortDirection = 'asc' | 'desc'

export type ClaimQuery = {
  mine: boolean;
  status: string;
  market: string;
  policyType: string;
  search: string;
  page: number;
  size: number;
  /** Null means the server's default order: most urgent first. */
  sort: { field: SortField; direction: SortDirection } | null;
}

export const PAGE_SIZES = [10, 25, 50]

const SORT_FIELDS: string[] = ['claimNumber', 'status', 'dueDate'] satisfies SortField[]

export const readQuery = (params: URLSearchParams): ClaimQuery => {
  const page = Number(params.get('page'))
  const size = Number(params.get('size'))
  const [field, direction] = (params.get('sort') ?? '').split(',')
  return {
    mine: params.get('view') !== 'all',
    status: params.get('status') ?? '',
    market: params.get('market') ?? '',
    policyType: params.get('type') ?? '',
    search: params.get('search') ?? '',
    page: Number.isInteger(page) && page > 0 ? page : 0,
    size: PAGE_SIZES.includes(size) ? size : PAGE_SIZES[0],
    sort: SORT_FIELDS.includes(field)
      ? { field: field as SortField, direction: direction === 'desc' ? 'desc' : 'asc' }
      : null,
  }
}

/** Defaults are left out to keep the URL short. */
export const writeQuery = (query: ClaimQuery): URLSearchParams => {
  const params = new URLSearchParams()
  if (!query.mine) params.set('view', 'all')
  if (query.status) params.set('status', query.status)
  if (query.market) params.set('market', query.market)
  if (query.policyType) params.set('type', query.policyType)
  if (query.search) params.set('search', query.search)
  if (query.sort) params.set('sort', `${query.sort.field},${query.sort.direction}`)
  if (query.page) params.set('page', String(query.page))
  if (query.size !== PAGE_SIZES[0]) params.set('size', String(query.size))
  return params
}
