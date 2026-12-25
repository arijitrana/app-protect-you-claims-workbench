import { useEffect, useState } from 'react'
import axios from 'axios'
import { toast } from 'react-toastify'
import { Alert, Button, Chip, CircularProgress, Paper } from '@mui/material'
import type { ClaimDetail, MessageStatus, Repairer, RepairerMessage } from '../../types/Types'
import { formatDateTime } from '../../utils/formatDate'
import { useGet } from '../../utils/useGet'
import MessageForm from './MessageForm'

const REFRESH_INTERVAL_MS = 5000

const STATUS: Record<MessageStatus, { label: string; color: 'default' | 'success' | 'error' }> = {
  PENDING: { label: 'Sending', color: 'default' },
  SENT: { label: 'Sent', color: 'success' },
  FAILED: { label: 'Not delivered', color: 'error' },
}

const ClaimMessages: React.FC<{ claim: ClaimDetail }> = ({ claim }) => {
  const url = `/api/v1/claims/${claim.id}/messages`
  const { data: messages, loading, retry, setData } = useGet<RepairerMessage[]>(url)
  const repairers = useGet<Repairer[]>(`/api/v1/claims/${claim.id}/repairers`)
  const [retryingId, setRetryingId] = useState<number | null>(null)

  // Messages are delivered in the background, so check again while any is still being sent.
  // Any change to the list cancels the check, so an older answer cannot replace it.
  useEffect(() => {
    if (!messages?.some(({ status }) => status === 'PENDING')) {
      return
    }
    const controller = new AbortController()
    const timer = setInterval(() => {
      axios.get<RepairerMessage[]>(url, { signal: controller.signal })
        .then(({ data }) => setData(data))
        .catch(() => { /* Keep showing the current list and check again later */ })
    }, REFRESH_INTERVAL_MS)
    return () => {
      clearInterval(timer)
      controller.abort()
    }
  }, [messages, url, setData])

  const handleRetry = async (id: number) => {
    setRetryingId(id)
    try {
      const { data } = await axios.post<RepairerMessage>(`${url}/${id}/retry`)
      setData((messages ?? []).map(message => message.id === id ? data : message))
    } catch {
      toast.error('Unable to send the message again. Please try again.')
    } finally {
      setRetryingId(null)
    }
  }

  if (loading || repairers.loading) {
    return <div className="claim-loading"><CircularProgress aria-label="Loading messages" /></div>
  }

  if (!messages || !repairers.data) {
    const handleReload = () => {
      if (!messages) retry()
      if (!repairers.data) repairers.retry()
    }
    return (
      <Alert severity="error" action={<Button color="inherit" size="small" onClick={handleReload}>Retry</Button>}>
        Unable to load the messages. Please try again.
      </Alert>
    )
  }

  return (
    <>
      {repairers.data.length
        ? <MessageForm url={url} repairers={repairers.data} onSent={message => setData([message, ...messages])} />
        : <Alert severity="info" className="message-form">No repairer is available for this type of claim in this market.</Alert>
      }

      {messages.length === 0
        ? <Alert severity="info">No messages sent yet.</Alert>
        : <Paper component="ol" className="claim-timeline">
            {messages.map(({ id, repairerName, messageText, status, createdByName, createdOn }) => (
              <li key={id}>
                <div className="message-title">
                  <span className="event-title">To {repairerName}</span>
                  <Chip size="small" variant="outlined" label={STATUS[status].label} color={STATUS[status].color} />
                  {status === 'FAILED' &&
                    <Button size="small" disabled={retryingId !== null} onClick={() => handleRetry(id)}>Send again</Button>
                  }
                </div>
                <div className="message-text">{messageText}</div>
                <div className="event-meta">{createdByName} · <time dateTime={createdOn}>{formatDateTime(createdOn)}</time></div>
              </li>
            ))}
          </Paper>
      }
    </>
  )
}

export default ClaimMessages
