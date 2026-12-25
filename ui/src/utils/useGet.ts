import { useCallback, useEffect, useState } from 'react'
import axios from 'axios'

interface Result<T> {
  /** The request this result belongs to. A different current request means it is still loading. */
  key: string
  data: T | null
  error: unknown
}

/** Loads data from the API, and again when the URL changes. Old requests are cancelled. */
export const useGet = <T>(url: string) => {
  const [attempt, setAttempt] = useState(0)
  const [result, setResult] = useState<Result<T>>({ key: '', data: null, error: null })
  const key = `${url}#${attempt}`
  const loading = result.key !== key

  useEffect(() => {
    const controller = new AbortController()
    axios.get<T>(url, { signal: controller.signal })
      .then(({ data }) => setResult({ key, data, error: null }))
      .catch(error => {
        if (!axios.isCancel(error)) {
          setResult({ key, data: null, error })
        }
      })
    return () => controller.abort()
  }, [key, url])

  /** Shows data the server returned after a change, without loading it again. */
  const setData = useCallback((data: T) => setResult({ key, data, error: null }), [key])

  return {
    data: loading ? null : result.data,
    error: loading ? null : result.error,
    loading,
    setData,
    retry: () => setAttempt(previous => previous + 1),
  }
}
