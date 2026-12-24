import { useState } from 'react'
import axios from 'axios'
import { Controller, useForm, useWatch } from 'react-hook-form'
import { toast } from 'react-toastify'
import { Alert, Button, Dialog, DialogActions, DialogContent, DialogTitle, MenuItem, TextField } from '@mui/material'
import type { ClaimDetail, ClaimStatus } from '../../types/Types'
import { STATUS_LABELS } from '../../utils/labels'

const MAX_REASON_LENGTH = 500

interface StatusForm {
  status: ClaimStatus | ''
  reason: string
}

interface StatusDialogProps {
  claim: ClaimDetail
  onClose: () => void
  /** Receives the claim as saved by the server. */
  onChanged: (claim: ClaimDetail) => void
  onReload: () => void
}

type SaveError = 'conflict' | 'failed'

const StatusDialog: React.FC<StatusDialogProps> = ({ claim, onClose, onChanged, onReload }) => {
  const [saveError, setSaveError] = useState<SaveError | null>(null)
  const { control, register, handleSubmit, formState: { errors, isSubmitting } } = useForm<StatusForm>({
    // With only one possible step there is nothing to choose
    defaultValues: { status: claim.nextStatuses.length === 1 ? claim.nextStatuses[0] : '', reason: '' },
  })
  const reasonRequired = useWatch({ control, name: 'status' }) === 'REJECTED'
  const conflict = saveError === 'conflict'

  const onSubmit = async ({ status, reason }: StatusForm) => {
    setSaveError(null)
    try {
      // The version lets the server refuse the change if someone else updated the claim first
      const { data } = await axios.post<ClaimDetail>(`/api/v1/claims/${claim.id}/transitions`, {
        version: claim.version,
        status,
        reason: reason.trim() || null,
      })
      toast.success(`${data.claimNumber} is now ${STATUS_LABELS[data.status].toLowerCase()}`)
      onChanged(data)
    } catch (error) {
      setSaveError(axios.isAxiosError(error) && error.response?.status === 409 ? 'conflict' : 'failed')
    }
  }

  return (
    <Dialog open onClose={isSubmitting ? undefined : onClose} fullWidth maxWidth="xs" aria-labelledby="status-dialog-title">
      <form onSubmit={handleSubmit(onSubmit)} noValidate>
        <DialogTitle id="status-dialog-title">Change status of {claim.claimNumber}</DialogTitle>
        <DialogContent>
          {conflict &&
            <Alert severity="warning">
              Someone else changed this claim, so your change was not saved. Reload it to see the latest details.
            </Alert>
          }
          {saveError === 'failed' && <Alert severity="error">Unable to change the status. Please try again.</Alert>}
          <Controller
            name="status"
            control={control}
            rules={{ required: 'Choose a status' }}
            render={({ field: { ref, ...field } }) => (
              <TextField
                {...field}
                inputRef={ref}
                select
                label={`From ${STATUS_LABELS[claim.status]} to`}
                fullWidth
                margin="normal"
                disabled={conflict}
                error={!!errors.status}
                helperText={errors.status?.message}
              >
                {claim.nextStatuses.map(status => (
                  <MenuItem key={status} value={status}>{STATUS_LABELS[status]}</MenuItem>
                ))}
              </TextField>
            )}
          />
          <TextField
            label={reasonRequired ? 'Reason' : 'Reason (optional)'}
            multiline
            minRows={3}
            fullWidth
            margin="normal"
            error={!!errors.reason}
            helperText={errors.reason?.message ?? 'Shown in the claim timeline'}
            {...register('reason', {
              maxLength: { value: MAX_REASON_LENGTH, message: `Use at most ${MAX_REASON_LENGTH} characters` },
              validate: (reason, { status }) =>
                status !== 'REJECTED' || !!reason.trim() || 'A reason is required to reject a claim',
            })}
          />
        </DialogContent>
        <DialogActions>
          <Button onClick={onClose} disabled={isSubmitting}>Cancel</Button>
          {conflict
            ? <Button variant="contained" onClick={onReload}>Reload claim</Button>
            : <Button type="submit" variant="contained" disabled={isSubmitting}>{isSubmitting ? 'Saving...' : 'Save'}</Button>
          }
        </DialogActions>
      </form>
    </Dialog>
  )
}

export default StatusDialog
