import { useState, FormEvent } from 'react';
import { useNavigate, Link as RouterLink } from 'react-router-dom';
import {
  Box,
  Card,
  CardContent,
  TextField,
  Button,
  Typography,
  Checkbox,
  FormControlLabel,
  Alert,
  CircularProgress,
  Link,
  Container,
} from '@mui/material';
import { useAppDispatch, useAppSelector } from '../store/hooks';
import { register, clearError } from '../store/authSlice';

/**
 * Register Page
 * Patient registration with GDPR consent
 * 
 * Story 1.7: React Foundation
 * Story 2.1: Patient Registration
 */

const Register = () => {
  const dispatch = useAppDispatch();
  const navigate = useNavigate();
  const { isLoading, error } = useAppSelector((state) => state.auth);

  const [fullName, setFullName] = useState('');
  const [email, setEmail] = useState('');
  const [phone, setPhone] = useState('');
  const [password, setPassword] = useState('');
  const [confirmPassword, setConfirmPassword] = useState('');
  const [gdprConsent, setGdprConsent] = useState(false);

  const [formErrors, setFormErrors] = useState<Record<string, string>>({});

  const validateForm = (): boolean => {
    const errors: Record<string, string> = {};

    // Validate full name
    if (fullName.trim().length < 2) {
      errors.fullName = 'El nombre debe tener al menos 2 caracteres';
    }

    // Validate email
    const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
    if (!emailRegex.test(email)) {
      errors.email = 'Email inválido';
    }

    // Validate phone (Spanish format: +34XXXXXXXXX)
    const phoneRegex = /^\+34[0-9]{9}$/;
    if (!phoneRegex.test(phone)) {
      errors.phone = 'Teléfono debe tener formato +34XXXXXXXXX';
    }

    // Validate password
    const passwordRegex = /^(?=.*[A-Z])(?=.*[0-9]).{8,}$/;
    if (!passwordRegex.test(password)) {
      errors.password = 'La contraseña debe tener al menos 8 caracteres, 1 mayúscula y 1 número';
    }

    // Confirm password
    if (password !== confirmPassword) {
      errors.confirmPassword = 'Las contraseñas no coinciden';
    }

    // GDPR consent
    if (!gdprConsent) {
      errors.gdprConsent = 'Debes aceptar la Política de Privacidad';
    }

    setFormErrors(errors);
    return Object.keys(errors).length === 0;
  };

  const handleSubmit = async (e: FormEvent) => {
    e.preventDefault();
    
    if (!validateForm()) {
      return;
    }

    dispatch(clearError());
    
    const result = await dispatch(
      register({
        fullName,
        email,
        phone,
        password,
        gdprConsent,
      })
    );
    
    if (register.fulfilled.match(result)) {
      // Registration successful - redirect to email verification
      // Story 2.1: Email Verification Flow
      navigate('/verify-email', { state: { email } });
    }
  };

  return (
    <Container maxWidth="sm">
      <Box
        sx={{
          minHeight: '100vh',
          display: 'flex',
          alignItems: 'center',
          justifyContent: 'center',
          py: 4,
        }}
      >
        <Card sx={{ width: '100%', maxWidth: 500 }}>
          <CardContent sx={{ p: 4 }}>
            {/* Logo and title */}
            <Box sx={{ textAlign: 'center', mb: 4 }}>
              <Typography variant="h4" component="h1" gutterBottom>
                Crear Cuenta
              </Typography>
              <Typography variant="body2" color="text.secondary">
                Regístrate como paciente en DentalBooking
              </Typography>
            </Box>

            {/* Error alert */}
            {error && (
              <Alert severity="error" sx={{ mb: 3 }}>
                {error}
              </Alert>
            )}

            {/* Register form */}
            <form onSubmit={handleSubmit}>
              <TextField
                fullWidth
                label="Nombre Completo"
                value={fullName}
                onChange={(e) => setFullName(e.target.value)}
                required
                margin="normal"
                autoComplete="name"
                error={!!formErrors.fullName}
                helperText={formErrors.fullName}
                autoFocus
              />

              <TextField
                fullWidth
                label="Email"
                type="email"
                value={email}
                onChange={(e) => setEmail(e.target.value)}
                required
                margin="normal"
                autoComplete="email"
                error={!!formErrors.email}
                helperText={formErrors.email}
              />

              <TextField
                fullWidth
                label="Teléfono"
                value={phone}
                onChange={(e) => setPhone(e.target.value)}
                required
                margin="normal"
                autoComplete="tel"
                placeholder="+34612345678"
                error={!!formErrors.phone}
                helperText={formErrors.phone || 'Formato: +34XXXXXXXXX'}
              />

              <TextField
                fullWidth
                label="Contraseña"
                type="password"
                value={password}
                onChange={(e) => setPassword(e.target.value)}
                required
                margin="normal"
                autoComplete="new-password"
                error={!!formErrors.password}
                helperText={formErrors.password || 'Mínimo 8 caracteres, 1 mayúscula y 1 número'}
              />

              <TextField
                fullWidth
                label="Confirmar Contraseña"
                type="password"
                value={confirmPassword}
                onChange={(e) => setConfirmPassword(e.target.value)}
                required
                margin="normal"
                autoComplete="new-password"
                error={!!formErrors.confirmPassword}
                helperText={formErrors.confirmPassword}
              />

              <FormControlLabel
                control={
                  <Checkbox
                    checked={gdprConsent}
                    onChange={(e) => setGdprConsent(e.target.checked)}
                    color="primary"
                  />
                }
                label={
                  <Typography variant="body2">
                    Acepto la{' '}
                    <Link href="/privacy-policy" target="_blank" underline="hover">
                      Política de Privacidad
                    </Link>{' '}
                    y el procesamiento de mis datos personales (GDPR)
                  </Typography>
                }
                sx={{ mt: 2 }}
              />
              {formErrors.gdprConsent && (
                <Typography variant="caption" color="error" sx={{ display: 'block', mt: 1 }}>
                  {formErrors.gdprConsent}
                </Typography>
              )}

              <Button
                type="submit"
                fullWidth
                variant="contained"
                size="large"
                disabled={isLoading}
                sx={{ mt: 3, mb: 2 }}
              >
                {isLoading ? <CircularProgress size={24} /> : 'Registrarse'}
              </Button>

              {/* Login link */}
              <Box sx={{ textAlign: 'center', mt: 2 }}>
                <Typography variant="body2" color="text.secondary">
                  ¿Ya tienes una cuenta?{' '}
                  <Link
                    component={RouterLink}
                    to="/login"
                    variant="body2"
                    underline="hover"
                  >
                    Inicia Sesión
                  </Link>
                </Typography>
              </Box>
            </form>
          </CardContent>
        </Card>
      </Box>
    </Container>
  );
};

export default Register;

