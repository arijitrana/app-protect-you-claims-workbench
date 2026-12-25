import { useEffect, useState } from 'react'
import axios from 'axios'
import { Navigate, Route, Routes } from 'react-router'
import { Bounce, ToastContainer } from 'react-toastify'
import { Alert, Button, CircularProgress } from '@mui/material'
import './App.scss'
import ClaimPage from './pages/claim/ClaimPage'
import Dashboard from './pages/dashboard/Dashboard'
import Login from './pages/login/Login'
import Footer from './templates/Footer'
import Header from './templates/Header'
import type { User } from './types/Types'

type AuthStatus = 'loading' | 'loggedIn' | 'loggedOut' | 'error'

interface AuthState {
  status: AuthStatus
  user: User | null
}

/**
 * Ask the backend who is logged in.
 * 401 means nobody is. Any other failure is reported as an error,
 * so a backend problem does not look like a logout.
 */
const fetchAuth = async (): Promise<AuthState> => {
  try {
    const { data } = await axios.get<User>('/api/v1/user-details')
    return { status: 'loggedIn', user: data }
  } catch (error) {
    const unauthorized = axios.isAxiosError(error) && error.response?.status === 401
    return { status: unauthorized ? 'loggedOut' : 'error', user: null }
  }
}

function App() {
  const [{ status, user }, setAuth] = useState<AuthState>({ status: 'loading', user: null })

  useEffect(() => {
    fetchAuth().then(setAuth)
  }, [])

  /**
   * If the session expires while working, any API call returns 401: go back to login
   */
  useEffect(() => {
    const id = axios.interceptors.response.use(undefined, error => {
      if (axios.isAxiosError(error) && error.response?.status === 401) {
        setAuth({ status: 'loggedOut', user: null })
      }
      return Promise.reject(error)
    })
    return () => axios.interceptors.response.eject(id)
  }, [])

  const handleLogin = async () => setAuth(await fetchAuth())

  const handleRetry = async () => {
    setAuth({ status: 'loading', user: null })
    setAuth(await fetchAuth())
  }

  const handleLogout = () => {
    setAuth({ status: 'loggedOut', user: null })
  }

  const loggedIn = status === 'loggedIn'

  return (
    <>
      {/* Toastr */}
      <ToastContainer
        autoClose={5000}
        position="top-right"
        limit={400}
        newestOnTop={true}
        closeButton={true}
        hideProgressBar={false}
        closeOnClick={true}
        draggable={false}
        pauseOnFocusLoss={false}
        transition={Bounce}
        theme="colored"
      />

      {status === 'loading' &&
        <div className="app-status">
          <CircularProgress aria-label="Loading" />
        </div>
      }

      {status === 'error' &&
        <div className="app-status">
          <Alert severity="error" action={<Button color="inherit" size="small" onClick={handleRetry}>Retry</Button>}>
            Unable to reach the server. Please try again.
          </Alert>
        </div>
      }

      {/* Header */}
      {user &&
        <Header userName={`${user.firstName} ${user.lastName}`} onLogout={handleLogout} />
      }

      {(loggedIn || status === 'loggedOut') &&
        <Routes>
          <Route path="/login" element={loggedIn ? <Navigate to="/" replace /> : <Login onLogin={handleLogin} />} />
          <Route path="/" element={loggedIn ? <Dashboard /> : <Navigate to="/login" replace />} />
          <Route path="/claims/:claimId" element={loggedIn ? <ClaimPage /> : <Navigate to="/login" replace />} />
          <Route path="*" element={<Navigate to="/" replace />} />
        </Routes>
      }

      {/* Footer */}
      {loggedIn &&
        <Footer />
      }
    </>
  )
}

export default App
