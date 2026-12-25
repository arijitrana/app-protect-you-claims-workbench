import { useState } from 'react'
import axios from 'axios'
import { toast } from 'react-toastify'
import { Button, Grid } from '@mui/material'

interface HeaderProps {
  userName: string
  onLogout: () => void
}

const Header: React.FC<HeaderProps> = ({ userName, onLogout }) => {
  const [loggingOut, setLoggingOut] = useState(false)

  const handleLogout = async () => {
    setLoggingOut(true)
    try {
      await axios.post('/api/logout')
      onLogout()
    } catch {
      toast.error('Unable to log out. Please try again.')
      setLoggingOut(false)
    }
  }

  return (
    <Grid container component="header" className="header" spacing={0}>
      <Grid size={{ sm: 6, xs: 8 }} className="branding">
        <span>ProtectYou Insurance</span>
      </Grid>
      <Grid size={{ sm: 6, xs: 4 }} className="logout">
        <span className="user-name">{userName}</span>
        <Button color="inherit" size="small" onClick={handleLogout} disabled={loggingOut}>
          Logout
        </Button>
      </Grid>
    </Grid>
  )
}

export default Header
