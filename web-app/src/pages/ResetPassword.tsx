import React, { useState, useEffect, FormEvent } from 'react';
import { useNavigate, useSearchParams, Link as RouterLink } from 'react-router-dom';
import {
  Box,
  Container,
  Paper,
  Typography,
  TextField,
  Button,
  Alert,
  CircularProgress,
  Link,
  LinearProgress,
} from '@mui/material';
import axios from 'axios';

/**
 * Reset Password Page
 * Story 2.3: Password Recovery Flow
 * 
 * User clicks link in email → Token validated → New password form → Password reset
 */
const ResetPassword: React.FC = () => {
  const navigate = useNavigate();
  const [searchParams] = useSearchParams();
  const token = searchParams.get('token');

  const [newPassword, setNewPassword] = useState('');
  const [confirmPassword, setConfirmPassword] = useState('');
  const [email, setEmail] = useState('');
  
  const [validatingToken, setValidatingToken] = useState(true);
  const [tokenValid, setTokenValid] = useState(false);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [success, setSuccess] = useState(false);

  // Password strength
  const [passwordStrength, setPasswordStrength] = useState<'weak' | 'medium' | 'strong'>('weak');

  // Validate token on mount
  useEffect(() => {
    const validateToken = async () => {
      if (!token) {
        setError('Token no proporcionado');
        setTokenValid(false);
        setValidatingToken(false);
        return;
      }

      try {
        const response = await axios.get(
          `${import.meta.env.VITE_API_URL || 'http://localhost:8081'}/api/v1/auth/reset-password/validate`,
          { params: { token } }
        );

        if (response.data.valid) {
          setTokenValid(true);
          setEmail(response.data.email || '');
        } else {
          setError('El enlace es inválido o ha expirado');
          setTokenValid(false);
        }
      } catch (err: any) {
        setError('Error al validar token');
        setTokenValid(false);
      } finally {
        setValidatingToken(false);
      }
    };

    validateToken();
  }, [token]);

  // Calculate password strength
  useEffect(() => {
    if (!newPassword) {
      setPasswordStrength('weak');
      return;
    }

    let strength: 'weak' | 'medium' | 'strong' = 'weak';
    
    if (newPassword.length >= 8) {
      strength = 'medium';
      
      // Check for uppercase, lowercase, number, special char
      const hasUpperCase = /[A-Z]/.test(newPassword);
      const hasLowerCase = /[a-z]/.test(newPassword);
      const hasNumber = /[0-9]/.test(newPassword);
      const hasSpecialChar = /[!@#$%^&*(),.?":{}|<>]/.test(newPassword);
      
      if (hasUpperCase && hasLowerCase && hasNumber && (hasSpecialChar || newPassword.length >= 12)) {
        strength = 'strong';
      }
    }

    setPasswordStrength(strength);
  }, [newPassword]);

  const handleSubmit = async (e: FormEvent) => {
    e.preventDefault();
    setError(null);

    // Validate passwords match
    if (newPassword !== confirmPassword) {
      setError('Las contraseñas no coinciden');
      return;
    }

    // Validate password strength
    if (passwordStrength === 'weak') {
      setError('La contraseña es muy débil. Debe tener al menos 8 caracteres, 1 mayúscula y 1 número.');
      return;
    }

    setLoading(true);

    try {
      await axios.post(
        `${import.meta.env.VITE_API_URL || 'http://localhost:8081'}/api/v1/auth/reset-password`,
        {
          token,
          newPassword,
          confirmPassword,
        }
      );

      setSuccess(true);
      
      // Redirect to login after 3 seconds
      setTimeout(() => {
        navigate('/login', { 
          state: { message: 'Contraseña actualizada correctamente. Puedes iniciar sesión con tu nueva contraseña.' } 
        });
      }, 3000);
    } catch (err: any) {
      setError(
        err.response?.data?.error ||
          'Error al restablecer contraseña. Por favor intenta de nuevo.'
      );
    } finally {
      setLoading(false);
    }
  };

  // Validating token
  if (validatingToken) {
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
          <Paper elevation={3} sx={{ p: 4, width: '100%', textAlign: 'center' }}>
            <CircularProgress sx={{ mb: 2 }} />
            <Typography variant="body1">Validando enlace de recuperación...</Typography>
          </Paper>
        </Box>
      </Container>
    );
  }

  // Invalid token
  if (!tokenValid) {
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
            <Typography variant="h4" component="h1" gutterBottom color="error">
              Enlace Inválido
            </Typography>
            
            <Alert severity="error" sx={{ my: 3 }}>
              {error || 'El enlace de recuperación es inválido o ha expirado'}
            </Alert>

            <Typography variant="body2" color="text.secondary" sx={{ mb: 3 }}>
              Los enlaces de recuperación expiran después de 1 hora por seguridad.
              Por favor, solicita un nuevo enlace.
            </Typography>

            <Button
              component={RouterLink}
              to="/forgot-password"
              variant="contained"
              fullWidth
            >
              Solicitar Nuevo Enlace
            </Button>

            <Box sx={{ textAlign: 'center', mt: 2 }}>
              <Link
                component={RouterLink}
                to="/login"
                variant="body2"
                underline="hover"
              >
                ← Volver al login
              </Link>
            </Box>
          </Paper>
        </Box>
      </Container>
    );
  }

  // Success state
  if (success) {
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
            <Box sx={{ textAlign: 'center' }}>
              <Typography variant="h4" component="h1" gutterBottom color="success.main">
                ✓ Contraseña Actualizada
              </Typography>
              
              <Alert severity="success" sx={{ my: 3 }}>
                Tu contraseña ha sido restablecida exitosamente.
              </Alert>

              <Typography variant="body2" color="text.secondary" sx={{ mb: 2 }}>
                Redirigiendo al login en 3 segundos...
              </Typography>

              <LinearProgress sx={{ mb: 2 }} />

              <Button
                component={RouterLink}
                to="/login"
                variant="contained"
                fullWidth
              >
                Ir al Login Ahora
              </Button>
            </Box>
          </Paper>
        </Box>
      </Container>
    );
  }

  // Reset password form
  const getPasswordStrengthColor = () => {
    switch (passwordStrength) {
      case 'strong': return 'success.main';
      case 'medium': return 'warning.main';
      default: return 'error.main';
    }
  };

  const getPasswordStrengthLabel = () => {
    switch (passwordStrength) {
      case 'strong': return 'Fuerte';
      case 'medium': return 'Media';
      default: return 'Débil';
    }
  };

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
            <Typography variant="h4" component="h1" gutterBottom>
              Restablecer Contraseña
            </Typography>
            <Typography variant="body2" color="text.secondary">
              {email && `Para: ${email}`}
            </Typography>
          </Box>

          {/* Error Alert */}
          {error && (
            <Alert severity="error" sx={{ mb: 3 }}>
              {error}
            </Alert>
          )}

          {/* Form */}
          <form onSubmit={handleSubmit}>
            <TextField
              fullWidth
              label="Nueva Contraseña"
              type="password"
              value={newPassword}
              onChange={(e) => setNewPassword(e.target.value)}
              required
              margin="normal"
              autoComplete="new-password"
              autoFocus
              disabled={loading}
              helperText="Mínimo 8 caracteres, 1 mayúscula y 1 número"
            />

            {/* Password strength indicator */}
            {newPassword && (
              <Box sx={{ mb: 2 }}>
                <Box sx={{ display: 'flex', justifyContent: 'space-between', mb: 0.5 }}>
                  <Typography variant="caption" color="text.secondary">
                    Fortaleza:
                  </Typography>
                  <Typography variant="caption" color={getPasswordStrengthColor()}>
                    {getPasswordStrengthLabel()}
                  </Typography>
                </Box>
                <LinearProgress
                  variant="determinate"
                  value={passwordStrength === 'weak' ? 33 : passwordStrength === 'medium' ? 66 : 100}
                  sx={{
                    '& .MuiLinearProgress-bar': {
                      backgroundColor: getPasswordStrengthColor(),
                    },
                  }}
                />
              </Box>
            )}

            <TextField
              fullWidth
              label="Confirmar Contraseña"
              type="password"
              value={confirmPassword}
              onChange={(e) => setConfirmPassword(e.target.value)}
              required
              margin="normal"
              autoComplete="new-password"
              disabled={loading}
              error={confirmPassword !== '' && newPassword !== confirmPassword}
              helperText={
                confirmPassword !== '' && newPassword !== confirmPassword
                  ? 'Las contraseñas no coinciden'
                  : ''
              }
            />

            <Button
              type="submit"
              fullWidth
              variant="contained"
              size="large"
              disabled={loading || !newPassword || !confirmPassword}
              sx={{ mt: 3, mb: 2 }}
            >
              {loading ? <CircularProgress size={24} /> : 'Restablecer Contraseña'}
            </Button>
          </form>

          {/* Help Text */}
          <Box sx={{ mt: 3, p: 2, bgcolor: 'grey.50', borderRadius: 1 }}>
            <Typography variant="caption" color="text.secondary">
              <strong>Nota:</strong> Después de restablecer tu contraseña, todas tus sesiones activas en otros dispositivos serán cerradas por seguridad.
            </Typography>
          </Box>
        </Paper>
      </Box>
    </Container>
  );
};

export default ResetPassword;

