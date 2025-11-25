import React, { useState, useRef, useEffect } from 'react';
import {
  Box,
  Container,
  Paper,
  Typography,
  TextField,
  Button,
  Alert,
  CircularProgress,
  Stack,
} from '@mui/material';
import { useNavigate, useLocation } from 'react-router-dom';
import { useAppDispatch, useAppSelector } from '../store/hooks';
import axios from 'axios';

/**
 * Email Verification Page
 * Story 2.1: Patient Registration with Email Verification
 * 
 * Features:
 * - 6-digit code input with auto-advance
 * - Resend code button with 60s cooldown
 * - Success/error messages
 * - Redirect to dashboard on success
 */
const VerifyEmail: React.FC = () => {
  const navigate = useNavigate();
  const location = useLocation();
  const dispatch = useAppDispatch();
  const { token } = useAppSelector((state) => state.auth);

  // State
  const [code, setCode] = useState<string[]>(['', '', '', '', '', '']);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [success, setSuccess] = useState(false);
  const [resendCooldown, setResendCooldown] = useState(0);
  const [resending, setResending] = useState(false);

  // Refs for input fields
  const inputRefs = useRef<(HTMLInputElement | null)[]>([]);

  // Get email from location state (passed from registration) or auth state
  const userEmail = useAppSelector((state) => state.auth.user?.email);
  const email = location.state?.email || userEmail || '';

  // If no email available, show input field for manual entry
  const [manualEmail, setManualEmail] = useState('');
  const effectiveEmail = email || manualEmail;

  // Handle code input change
  const handleCodeChange = (index: number, value: string) => {
    // Only allow numbers
    if (value && !/^\d$/.test(value)) {
      return;
    }

    const newCode = [...code];
    newCode[index] = value;
    setCode(newCode);

    // Auto-advance to next input
    if (value && index < 5) {
      inputRefs.current[index + 1]?.focus();
    }

    // Auto-submit when all 6 digits are entered
    if (index === 5 && value) {
      const fullCode = [...newCode.slice(0, 5), value].join('');
      handleVerify(fullCode);
    }
  };

  // Handle backspace
  const handleKeyDown = (index: number, e: React.KeyboardEvent<HTMLDivElement>) => {
    if (e.key === 'Backspace' && !code[index] && index > 0) {
      inputRefs.current[index - 1]?.focus();
    }
  };

  // Handle paste
  const handlePaste = (e: React.ClipboardEvent) => {
    e.preventDefault();
    const pastedData = e.clipboardData.getData('text').replace(/\D/g, '').slice(0, 6);
    
    if (pastedData.length === 6) {
      const newCode = pastedData.split('');
      setCode(newCode);
      inputRefs.current[5]?.focus();
      handleVerify(pastedData);
    }
  };

  // Verify code
  const handleVerify = async (codeToVerify?: string) => {
    const fullCode = codeToVerify || code.join('');
    
    if (fullCode.length !== 6) {
      setError('Por favor ingresa los 6 dígitos del código');
      return;
    }

    setLoading(true);
    setError(null);

    // Validate email is available
    if (!effectiveEmail) {
      setError('Por favor ingresa tu email');
      return;
    }

    try {
      const response = await axios.post(
        `${import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080'}/api/v1/auth/verify-email`,
        { 
          email: effectiveEmail,
          code: fullCode 
        }
      );

      setSuccess(true);
      
      // Redirect to login after 2 seconds
      setTimeout(() => {
        navigate('/login', { 
          state: { message: '¡Email verificado! Ya puedes iniciar sesión.' }
        });
      }, 2000);
    } catch (err: any) {
      setError(err.response?.data?.error || 'Código incorrecto. Por favor intenta de nuevo.');
      setCode(['', '', '', '', '', '']);
      inputRefs.current[0]?.focus();
    } finally {
      setLoading(false);
    }
  };

  // Resend code
  const handleResendCode = async () => {
    if (resendCooldown > 0) return;

    setResending(true);
    setError(null);

    // Validate email is available
    if (!effectiveEmail) {
      setError('Por favor ingresa tu email');
      setResending(false);
      return;
    }

    try {
      await axios.post(
        `${import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080'}/api/v1/auth/resend-verification-code`,
        { email: effectiveEmail }
      );

      // Start 60-second cooldown
      setResendCooldown(60);
      setError(null);
      
      // Show success message
      setSuccess(true);
      setTimeout(() => setSuccess(false), 3000);
    } catch (err: any) {
      setError(err.response?.data?.error || 'Error al reenviar código');
    } finally {
      setResending(false);
    }
  };

  // Cooldown timer
  useEffect(() => {
    if (resendCooldown > 0) {
      const timer = setTimeout(() => {
        setResendCooldown((prev) => prev - 1);
      }, 1000);
      return () => clearTimeout(timer);
    }
  }, [resendCooldown]);

  // Focus first input on mount
  useEffect(() => {
    inputRefs.current[0]?.focus();
  }, []);

  return (
    <Container component="main" maxWidth="sm">
      <Box
        sx={{
          marginTop: 8,
          display: 'flex',
          flexDirection: 'column',
          alignItems: 'center',
        }}
      >
        <Paper elevation={3} sx={{ p: 4, width: '100%' }}>
          {/* Header */}
          <Box sx={{ textAlign: 'center', mb: 4 }}>
            <Typography component="h1" variant="h4" gutterBottom>
              Verifica tu Email
            </Typography>
            {email ? (
              <>
                <Typography variant="body2" color="text.secondary">
                  Hemos enviado un código de 6 dígitos a
                </Typography>
                <Typography variant="body1" fontWeight="bold" color="primary" sx={{ mt: 1 }}>
                  {email}
                </Typography>
              </>
            ) : (
              <Typography variant="body2" color="text.secondary">
                Ingresa tu email y el código de 6 dígitos que recibiste
              </Typography>
            )}
          </Box>

          {/* Email input if no email is available */}
          {!email && (
            <TextField
              fullWidth
              label="Email"
              type="email"
              value={manualEmail}
              onChange={(e) => setManualEmail(e.target.value)}
              required
              margin="normal"
              autoComplete="email"
              sx={{ mb: 3 }}
            />
          )}

          {/* Success Message */}
          {success && !error && (
            <Alert severity="success" sx={{ mb: 3 }}>
              {resending ? 'Código reenviado exitosamente' : '¡Email verificado! Redirigiendo...'}
            </Alert>
          )}

          {/* Error Message */}
          {error && (
            <Alert severity="error" sx={{ mb: 3 }}>
              {error}
            </Alert>
          )}

          {/* Code Inputs */}
          <Stack direction="row" spacing={2} justifyContent="center" sx={{ mb: 4 }}>
            {code.map((digit, index) => (
              <TextField
                key={index}
                inputRef={(el) => (inputRefs.current[index] = el)}
                value={digit}
                onChange={(e) => handleCodeChange(index, e.target.value)}
                onKeyDown={(e) => handleKeyDown(index, e)}
                onPaste={index === 0 ? handlePaste : undefined}
                inputProps={{
                  maxLength: 1,
                  style: {
                    textAlign: 'center',
                    fontSize: '2rem',
                    fontWeight: 'bold',
                  },
                }}
                sx={{
                  width: 60,
                  '& input': {
                    padding: '16px 0',
                  },
                }}
                disabled={loading || success}
              />
            ))}
          </Stack>

          {/* Verify Button */}
          <Button
            fullWidth
            variant="contained"
            size="large"
            onClick={() => handleVerify()}
            disabled={code.join('').length !== 6 || loading || success}
            sx={{ mb: 2 }}
          >
            {loading ? <CircularProgress size={24} /> : 'Verificar Código'}
          </Button>

          {/* Resend Code */}
          <Box sx={{ textAlign: 'center' }}>
            <Typography variant="body2" color="text.secondary" sx={{ mb: 1 }}>
              ¿No recibiste el código?
            </Typography>
            <Button
              variant="text"
              onClick={handleResendCode}
              disabled={resendCooldown > 0 || resending || success}
            >
              {resending ? (
                <>
                  <CircularProgress size={16} sx={{ mr: 1 }} />
                  Reenviando...
                </>
              ) : resendCooldown > 0 ? (
                `Reenviar código en ${resendCooldown}s`
              ) : (
                'Reenviar código'
              )}
            </Button>
          </Box>

          {/* Help Text */}
          <Box sx={{ mt: 3, textAlign: 'center' }}>
            <Typography variant="caption" color="text.secondary">
              El código expira en 15 minutos. Si tienes problemas, contacta con soporte.
            </Typography>
          </Box>
        </Paper>
      </Box>
    </Container>
  );
};

export default VerifyEmail;

