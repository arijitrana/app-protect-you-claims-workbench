import { useState } from 'react'
import axios from 'axios'
import { useForm } from 'react-hook-form'
import { Alert, Button, Card, CardContent, TextField, Typography } from '@mui/material'

interface LoginForm {
  email: string
  password: string
}

interface LoginProps {
  onLogin: () => Promise<void>
}

const getErrorMessage = (error: unknown): string => {
  if (axios.isAxiosError(error) && error.response?.status === 401) {
    return error.response.data?.message ?? 'Invalid Email or Password'
  }
  return 'Unable to sign in right now. Please try again.'
}

const Login: React.FC<LoginProps> = ({ onLogin }) => {
  const [loginError, setLoginError] = useState('')
  const { register, handleSubmit, formState: { errors, isSubmitting } } = useForm<LoginForm>({
    defaultValues: { email: '', password: '' },
  })

  const onSubmit = async ({ email, password }: LoginForm) => {
    setLoginError('')
    try {
      // Spring Security form login reads form fields, not JSON.
      await axios.post('/api/login', new URLSearchParams({ email: email.trim(), password }))
      await onLogin()
    } catch (error) {
      setLoginError(getErrorMessage(error))
    }
  }

  return (
    <main className="login-page">
      <Card className="login-card" elevation={3}>
        <CardContent>
          <Typography variant="h5" component="h1">Claims Workbench</Typography>
          <Typography variant="body2" className="login-subtitle">Sign in to manage your claims</Typography>

          <form onSubmit={handleSubmit(onSubmit)} noValidate>
            {loginError && <Alert severity="error">{loginError}</Alert>}
            <TextField
              label="Email"
              type="email"
              autoComplete="username"
              autoFocus
              fullWidth
              margin="normal"
              error={!!errors.email}
              helperText={errors.email?.message}
              {...register('email', {
                required: 'Email is required',
                pattern: { value: /^\s*[^\s@]+@[^\s@]+\.[^\s@]+\s*$/, message: 'Enter a valid email' },
              })}
            />
            <TextField
              label="Password"
              type="password"
              autoComplete="current-password"
              fullWidth
              margin="normal"
              error={!!errors.password}
              helperText={errors.password?.message}
              {...register('password', { required: 'Password is required' })}
            />
            <Button type="submit" variant="contained" size="large" fullWidth disabled={isSubmitting}>
              {isSubmitting ? 'Signing in...' : 'Sign in'}
            </Button>
          </form>
        </CardContent>
      </Card>
    </main>
  )
}

export default Login
