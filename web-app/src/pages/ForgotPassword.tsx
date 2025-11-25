import React, { useState, FormEvent } from 'react';
import { Link as RouterLink } from 'react-router-dom';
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
} from '@mui/material';
import axios from 'axios';

/**
 * Forgot Password Page
 * Story 2.3: Password Recovery Flow
 * 
 * User enters email → Backend sends recovery link → Success message shown
 */
const ForgotPassword: React.FC = () => {
  const [email, setEmail] = useState('');
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [success, setSuccess] = useState(false);

  const handleSubmit = async (e: FormEvent) => {
    e.preventDefault();
    setError(null);
    setLoading(true);

    try {
      await axios.post(
        `${import.meta.env.VITE_API_URL || 'http://localhost:8081'}/api/v1/auth/forgot-password`,
        { email }
      );

      setSuccess(true);
    } catch (err: any) {
      setError(
        err.response?.data?.error ||
          'Error al procesar solicitud. Por favor intenta de nuevo.'
      );
    } finally {
      setLoading(false);
    }
  };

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
            {/* Success State */}
            <Box sx={{ textAlign: 'center' }}>
              <Typography variant="h4" component="h1" gutterBottom color="success.main">
                ✓ Correo Enviado
              </Typography>
              
              <Alert severity="success" sx={{ my: 3 }}>
                Si el email existe en nuestro sistema, recibirás un enlace de recuperación en los próximos 5 minutos.
              </Alert>

              <Typography variant="body2" color="text.secondary" sx={{ mb: 3 }}>
                Revisa tu bandeja de entrada y también la carpeta de spam.
                El enlace expirará en 1 hora.
              </Typography>

              <Typography variant="body2" sx={{ mb: 2 }}>
                Email enviado a: <strong>{email}</strong>
              </Typography>

              <Button
                component={RouterLink}
                to="/login"
                variant="contained"
                fullWidth
                sx={{ mt: 2 }}
              >
                Volver al Login
              </Button>
            </Box>
          </Paper>
        </Box>
      </Container>
    );
  }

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
              Recuperar Contraseña
            </Typography>
            <Typography variant="body2" color="text.secondary">
              Ingresa tu email y te enviaremos un enlace para restablecer tu contraseña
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
              label="Email"
              type="email"
              value={email}
              onChange={(e) => setEmail(e.target.value)}
              required
              margin="normal"
              autoComplete="email"
              autoFocus
              disabled={loading}
            />

            <Button
              type="submit"
              fullWidth
              variant="contained"
              size="large"
              disabled={loading || !email}
              sx={{ mt: 3, mb: 2 }}
            >
              {loading ? <CircularProgress size={24} /> : 'Enviar Enlace de Recuperación'}
            </Button>

            {/* Back to login */}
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
          </form>

          {/* Help Text */}
          <Box sx={{ mt: 3, p: 2, bgcolor: 'grey.50', borderRadius: 1 }}>
            <Typography variant="caption" color="text.secondary">
              <strong>Nota:</strong> Por seguridad, no revelaremos si el email existe o no en nuestro sistema.
              Si no recibes el correo en 5 minutos, verifica que el email sea correcto.
            </Typography>
          </Box>
        </Paper>
      </Box>
    </Container>
  );
};

export default ForgotPassword;

