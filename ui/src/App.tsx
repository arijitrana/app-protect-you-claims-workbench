import { useEffect, useState } from 'react'
import { useLocation, useNavigate } from 'react-router'
import { Bounce, ToastContainer } from 'react-toastify'
import './App.scss'
import Dashboard from './pages/dashboard/Dashboard'
import Login from './pages/login/Login'
import Footer from './templates/Footer'
import Header from './templates/Header'
import type { User } from './types/Types'

const EMPTY_USER: User = {
  id: 0,
  email: '',
  firstName: '',
  lastName: '',
  role: ''
}

function App() {
  const navigate = useNavigate();
  const location = useLocation();
  const [loggedIn, setLoggedIn] = useState(false)
  const [userDetails, setUserDetails] = useState<User>(EMPTY_USER)

  /**
   * Check Authentication Status on Component Mount
   * If authenticated, fetch user details and show header and footer
   */
  useEffect(() => {
    if (loggedIn && (!userDetails.email || userDetails.email === '')) {
      // getUserDetails()
    }
  }, [loggedIn])


  /**
   * Fetch User Details on Component Mount
   */
  useEffect(() => {
    // getUserDetails()
  }, [])


  /**
   * Leave the login route once the user is logged in
   */
  useEffect(() => {
    if (loggedIn && location.pathname === "/login") {
      navigate("/", { replace: true });
    }
  }, [loggedIn, location.pathname, navigate]);


  const handleLogout = () => {
    setUserDetails(EMPTY_USER)
    setLoggedIn(false)
  }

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

      {/* Header */}
      {loggedIn &&
        <Header onLogout={handleLogout} />
      }
      {loggedIn ? <Dashboard /> : <Login onLogin={() => setLoggedIn(true)} />}

      {/* Footer */}
      {loggedIn &&
        <Footer />
      }
    </>
  )
}

export default App
