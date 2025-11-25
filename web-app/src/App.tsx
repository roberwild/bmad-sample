import { BrowserRouter, Routes, Route, Navigate } from 'react-router-dom';
import { ThemeProvider } from '@mui/material/styles';
import CssBaseline from '@mui/material/CssBaseline';
import theme from './theme';
import ProtectedRoute from './components/ProtectedRoute';
import SessionTimeoutModal from './components/SessionTimeoutModal';
import { useAppSelector } from './store/hooks';

// Pages
import Login from './pages/Login';
import Register from './pages/Register';
import Dashboard from './pages/DashboardComplete';
import VerifyEmail from './pages/VerifyEmail';
import ForgotPassword from './pages/ForgotPassword';
import ResetPassword from './pages/ResetPassword';
import Availability from './pages/Availability';
import AppointmentRequest from './pages/AppointmentRequest';
import MyAppointments from './pages/MyAppointments';

/**
 * App Component - Main application router
 * 
 * Routes:
 * - /login - Public login page
 * - /register - Public registration page
 * - /verify-email - Protected email verification page (Story 2.1)
 * - /dashboard - Protected dashboard
 * - / - Redirect to dashboard if authenticated, else login
 * 
 * Story 1.7: React Foundation
 * Story 2.1: Email Verification
 * Story 2.2: Login + Session Management
 */

// Inner component that can use hooks
function AppContent() {
  const { isAuthenticated } = useAppSelector((state) => state.auth);

  return (
    <>
      {/* Session Timeout Modal - Only show when authenticated */}
      {isAuthenticated && <SessionTimeoutModal />}
      
      <Routes>
        {/* Public routes */}
        <Route path="/login" element={<Login />} />
        <Route path="/register" element={<Register />} />
        <Route path="/forgot-password" element={<ForgotPassword />} />
        <Route path="/reset-password" element={<ResetPassword />} />

        {/* Semi-protected routes - Accessible with token even if UNVERIFIED */}
        <Route path="/verify-email" element={<VerifyEmail />} />
        <Route
          path="/dashboard"
          element={
            <ProtectedRoute>
              <Dashboard />
            </ProtectedRoute>
          }
        />
        <Route
          path="/availability"
          element={
            <ProtectedRoute>
              <Availability />
            </ProtectedRoute>
          }
        />
        <Route
          path="/request"
          element={
            <ProtectedRoute>
              <AppointmentRequest />
            </ProtectedRoute>
          }
        />
        <Route
          path="/appointments"
          element={
            <ProtectedRoute>
              <MyAppointments />
            </ProtectedRoute>
          }
        />

        {/* Root - Redirect based on auth status */}
        <Route path="/" element={<Navigate to="/dashboard" replace />} />

        {/* 404 - Redirect to dashboard/login */}
        <Route path="*" element={<Navigate to="/" replace />} />
      </Routes>
    </>
  );
}

function App() {
  return (
    <ThemeProvider theme={theme}>
      <CssBaseline />
      <BrowserRouter>
        <AppContent />
      </BrowserRouter>
    </ThemeProvider>
  );
}

export default App;

