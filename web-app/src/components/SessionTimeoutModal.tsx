import React, { useState, useEffect, useCallback, useRef } from 'react';
import {
  Dialog,
  DialogTitle,
  DialogContent,
  DialogActions,
  Button,
  Typography,
  Box,
  LinearProgress,
} from '@mui/material';
import { useAppDispatch } from '../store/hooks';
import { logout } from '../store/authSlice';
import { useNavigate } from 'react-router-dom';

/**
 * Session Timeout Modal
 * Story 2.2: Patient Login with Session Management
 * 
 * Features:
 * - Shows warning modal after 30 minutes
 * - 1-minute countdown before auto-logout
 * - "Stay Logged In" button to extend session
 */

interface SessionTimeoutModalProps {
  timeout?: number;
  warningPeriod?: number;
}

const SessionTimeoutModal: React.FC<SessionTimeoutModalProps> = ({
  timeout = 30 * 60 * 1000, // 30 minutes
  warningPeriod = 60 * 1000, // 1 minute
}) => {
  const dispatch = useAppDispatch();
  const navigate = useNavigate();

  const [showWarning, setShowWarning] = useState(false);
  const [secondsRemaining, setSecondsRemaining] = useState(60);
  
  const inactivityTimer = useRef<NodeJS.Timeout | null>(null);
  const warningTimer = useRef<NodeJS.Timeout | null>(null);
  const countdownInterval = useRef<NodeJS.Timeout | null>(null);

  const handleLogout = useCallback(async () => {
    if (inactivityTimer.current) clearTimeout(inactivityTimer.current);
    if (warningTimer.current) clearTimeout(warningTimer.current);
    if (countdownInterval.current) clearInterval(countdownInterval.current);

    await dispatch(logout());
    navigate('/login', { 
      state: { message: 'Tu sesión ha expirado por inactividad' } 
    });
  }, [dispatch, navigate]);

  const startSessionTimer = useCallback(() => {
    if (inactivityTimer.current) clearTimeout(inactivityTimer.current);
    if (warningTimer.current) clearTimeout(warningTimer.current);
    if (countdownInterval.current) clearInterval(countdownInterval.current);
    
    setShowWarning(false);
    setSecondsRemaining(60);

    inactivityTimer.current = setTimeout(() => {
      setShowWarning(true);
      setSecondsRemaining(60);

      countdownInterval.current = setInterval(() => {
        setSecondsRemaining((prev) => {
          if (prev <= 1) {
            handleLogout();
            return 0;
          }
          return prev - 1;
        });
      }, 1000);

      warningTimer.current = setTimeout(() => {
        handleLogout();
      }, warningPeriod);
    }, timeout);
  }, [timeout, warningPeriod, handleLogout]);

  const handleStayLoggedIn = useCallback(() => {
    startSessionTimer();
  }, [startSessionTimer]);

  useEffect(() => {
    startSessionTimer();

    return () => {
      if (inactivityTimer.current) clearTimeout(inactivityTimer.current);
      if (warningTimer.current) clearTimeout(warningTimer.current);
      if (countdownInterval.current) clearInterval(countdownInterval.current);
    };
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, []); // Only initialize once on mount

  const progress = (secondsRemaining / 60) * 100;

  return (
    <Dialog
      open={showWarning}
      onClose={(_, reason) => {
        if (reason === 'backdropClick' || reason === 'escapeKeyDown') {
          return;
        }
      }}
      maxWidth="sm"
      fullWidth
    >
      <DialogTitle>
        ⏰ Sesión a punto de expirar
      </DialogTitle>
      
      <DialogContent>
        <Typography variant="body1" gutterBottom>
          Tu sesión expirará por inactividad en:
        </Typography>
        
        <Box sx={{ my: 3, textAlign: 'center' }}>
          <Typography variant="h2" color="error" fontWeight="bold">
            {secondsRemaining}s
          </Typography>
        </Box>

        <LinearProgress 
          variant="determinate" 
          value={progress} 
          color="error"
          sx={{ mb: 2 }}
        />

        <Typography variant="body2" color="text.secondary">
          Por seguridad, cerramos tu sesión después de 30 minutos.
          Haz clic en "Continuar" para mantener tu sesión activa.
        </Typography>
      </DialogContent>

      <DialogActions sx={{ px: 3, pb: 3 }}>
        <Button 
          onClick={handleLogout} 
          color="inherit"
          variant="outlined"
        >
          Cerrar Sesión
        </Button>
        <Button 
          onClick={handleStayLoggedIn} 
          variant="contained"
          autoFocus
        >
          Continuar
        </Button>
      </DialogActions>
    </Dialog>
  );
};

export default SessionTimeoutModal;
