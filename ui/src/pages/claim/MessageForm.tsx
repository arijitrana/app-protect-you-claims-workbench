import { useState } from 'react'
import axios from 'axios'
import { Controller, useForm } from 'react-hook-form'
import { Alert, Button, MenuItem, Paper, TextField } from '@mui/material'
import type { Repairer, RepairerMessage } from '../../types/Types'

const MAX_MESSAGE_LENGTH = 2000

interface MessageFormValues {
  repairerId: number | ''
  messageText: string
}

interface MessageFormProps {
  url: string
  repairers: Repairer[]
  onSent: (message: RepairerMessage) => void
}

const MessageForm: React.FC<MessageFormProps> = ({ url, repairers, onSent }) => {
  const [failed, setFailed] = useState(false)
  const { control, register, handleSubmit, resetField, formState: { errors, isSubmitting } } = useForm<MessageFormValues>({
    // With only one repairer there is nothing to choose
    defaultValues: { repairerId: repairers.length === 1 ? repairers[0].id : '', messageText: '' },
  })

  const onSubmit = async ({ repairerId, messageText }: MessageFormValues) => {
    setFailed(false)
    try {
      const { data } = await axios.post<RepairerMessage>(url, { repairerId, messageText: messageText.trim() })
      resetField('messageText')
      onSent(data)
    } catch {
      setFailed(true)
    }
  }

  return (
    <Paper component="form" className="message-form" onSubmit={handleSubmit(onSubmit)} noValidate>
      {failed && <Alert severity="error">Unable to send the message. Please try again.</Alert>}
      <Controller
        name="repairerId"
        control={control}
        rules={{ required: 'Choose a repairer' }}
        render={({ field: { ref, ...field } }) => (
          <TextField
            {...field}
            inputRef={ref}
            select
            size="small"
            label="Repairer"
            error={!!errors.repairerId}
            helperText={errors.repairerId?.message}
          >
            {repairers.map(({ id, name }) => <MenuItem key={id} value={id}>{name}</MenuItem>)}
          </TextField>
        )}
      />
      <TextField
        label="Message"
        multiline
        minRows={2}
        error={!!errors.messageText}
        helperText={errors.messageText?.message}
        {...register('messageText', {
          maxLength: { value: MAX_MESSAGE_LENGTH, message: `Use at most ${MAX_MESSAGE_LENGTH} characters` },
          validate: text => !!text.trim() || 'Write a message',
        })}
      />
      <Button type="submit" variant="contained" disabled={isSubmitting}>{isSubmitting ? 'Sending...' : 'Send message'}</Button>
    </Paper>
  )
}

export default MessageForm
