import React, { useState, useEffect } from 'react';
import {
  Box,
  Container,
  Typography,
  TextField,
  Button,
  Card,
  CardContent,
  Checkbox,
  FormControlLabel,
  Alert,
  CircularProgress,
  Paper,
  Avatar,
  Chip,
  useTheme,
} from '@mui/material';
import {
  Check,
  CalendarToday,
  Person,
  AccessTime,
  ArrowBack,
  Celebration,
} from '@mui/icons-material';
import { useNavigate, useSearchParams } from 'react-router-dom';
import AppHeader from '../components/AppHeader';
import apiClient from '../api/client';
import { format } from 'date-fns';
import { es } from 'date-fns/locale';

/**
 * Appointment Request Page
 * Story 4.1: Appointment Request Form (Web)
 * 
 * Features:
 * - Pre-filled slot information
 * - Optional reason field (200 char limit)
 * - Confirmation checkbox
 * - Success screen with confetti
 */

interface SlotInfo {
  id: string;
  dentistId: string;
  dentistName: string;
  date: string;
  startTime: string;
  endTime: string;
  duration: number;
}

const AppointmentRequest: React.FC = () => {
  const theme = useTheme();
  const navigate = useNavigate();
  const [searchParams] = useSearchParams();
  const slotId = searchParams.get('slotId');

  const [loading, setLoading] = useState(true);
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [success, setSuccess] = useState(false);
  const [slotInfo, setSlotInfo] = useState<SlotInfo | null>(null);
  const [reason, setReason] = useState('');
  const [confirmAttendance, setConfirmAttendance] = useState(false);

  // Fetch slot information
  useEffect(() => {
    const fetchSlotInfo = async () => {
      if (!slotId) {
        setError('No se especificó un horario');
        setLoading(false);
        return;
      }

      try {
        const response = await apiClient.get('/calendar/availability', {
          params: {
            startDate: format(new Date(), 'yyyy-MM-dd'),
            endDate: format(new Date(Date.now() + 30 * 24 * 60 * 60 * 1000), 'yyyy-MM-dd'),
          },
        });

        const slot = response.data.slots.find((s: any) => s.id === slotId);
        if (!slot) {
          setError('El horario seleccionado ya no está disponible');
        } else {
          setSlotInfo(slot);
        }
      } catch (err: any) {
        console.error('Error fetching slot:', err);
        setError('Error al cargar información del horario');
      } finally {
        setLoading(false);
      }
    };

    fetchSlotInfo();
  }, [slotId]);

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setSubmitting(true);
    setError(null);

    try {
      await apiClient.post('/appointments/request', {
        slotId,
        reason: reason.trim(),
        confirmAttendance,
      });

      setSuccess(true);
    } catch (err: any) {
      console.error('Error creating request:', err);
      setError(err.response?.data?.error || 'Error al enviar solicitud');
    } finally {
      setSubmitting(false);
    }
  };

  // Loading state
  if (loading) {
    return (
      <Box sx={{ display: 'flex', flexDirection: 'column', minHeight: '100vh' }}>
        <AppHeader />
        <Container maxWidth="md" sx={{ mt: 4, textAlign: 'center' }}>
          <CircularProgress />
          <Typography variant="body2" color="text.secondary" sx={{ mt: 2 }}>
            Cargando información...
          </Typography>
        </Container>
      </Box>
    );
  }

  // Success state
  if (success) {
    return (
      <Box sx={{ display: 'flex', flexDirection: 'column', minHeight: '100vh' }}>
        <AppHeader />
        <Container maxWidth="md" sx={{ mt: 4 }}>
          <Paper elevation={3} sx={{ p: 6, textAlign: 'center', bgcolor: 'success.50' }}>
            <Celebration sx={{ fontSize: 80, color: 'success.main', mb: 2 }} />
            <Typography variant="h4" gutterBottom fontWeight={700} color="success.main">
              ¡Solicitud enviada con éxito!
            </Typography>
            <Typography variant="body1" color="text.secondary" sx={{ mb: 4 }}>
              Tu solicitud será revisada por nuestro personal. Te notificaremos cuando se confirme.
            </Typography>

            {slotInfo && (
              <Card sx={{ mb: 3, maxWidth: 400, mx: 'auto' }}>
                <CardContent>
                  <Chip label="Pendiente de validación" color="warning" size="small" sx={{ mb: 2 }} />
                  <Typography variant="subtitle2" color="text.secondary">
                    {format(new Date(slotInfo.date), "EEEE, d 'de' MMMM", { locale: es })}
                  </Typography>
                  <Typography variant="h6" fontWeight={600}>
                    {slotInfo.startTime} - {slotInfo.endTime}
                  </Typography>
                  <Typography variant="body2" color="text.secondary">
                    {slotInfo.dentistName}
                  </Typography>
                </CardContent>
              </Card>
            )}

            <Box sx={{ display: 'flex', gap: 2, justifyContent: 'center', mt: 4 }}>
              <Button
                variant="contained"
                onClick={() => navigate('/appointments')}
                size="large"
              >
                Ver mis citas
              </Button>
              <Button
                variant="outlined"
                onClick={() => navigate('/availability')}
              >
                Solicitar otra cita
              </Button>
            </Box>
          </Paper>
        </Container>
      </Box>
    );
  }

  // Error state (slot not found or invalid)
  if (error && !slotInfo) {
    return (
      <Box sx={{ display: 'flex', flexDirection: 'column', minHeight: '100vh' }}>
        <AppHeader />
        <Container maxWidth="md" sx={{ mt: 4 }}>
          <Alert severity="error" sx={{ mb: 3 }}>
            {error}
          </Alert>
          <Button
            variant="outlined"
            startIcon={<ArrowBack />}
            onClick={() => navigate('/availability')}
          >
            Volver al calendario
          </Button>
        </Container>
      </Box>
    );
  }

  // Request form
  return (
    <Box sx={{ display: 'flex', flexDirection: 'column', minHeight: '100vh' }}>
      <AppHeader />

      <Container maxWidth="md" sx={{ mt: 4, mb: 8 }}>
        <Button
          startIcon={<ArrowBack />}
          onClick={() => navigate('/availability')}
          sx={{ mb: 3 }}
        >
          Volver al calendario
        </Button>

        <Typography variant="h4" gutterBottom fontWeight={700}>
          Confirmar Solicitud de Cita
        </Typography>
        <Typography variant="body2" color="text.secondary" sx={{ mb: 4 }}>
          Revisa los detalles y confirma tu solicitud
        </Typography>

        {/* Slot Information Card */}
        {slotInfo && (
          <Card elevation={2} sx={{ mb: 4, bgcolor: 'primary.50' }}>
            <CardContent>
              <Box sx={{ display: 'flex', alignItems: 'center', gap: 2, mb: 2 }}>
                <Avatar sx={{ bgcolor: 'primary.main' }}>
                  <CalendarToday />
                </Avatar>
                <Box sx={{ flex: 1 }}>
                  <Typography variant="h6" fontWeight={600}>
                    {format(new Date(slotInfo.date), "EEEE, d 'de' MMMM 'de' yyyy", { locale: es })}
                  </Typography>
                  <Typography variant="body2" color="text.secondary">
                    {slotInfo.startTime} - {slotInfo.endTime} ({slotInfo.duration} minutos)
                  </Typography>
                </Box>
              </Box>
              <Box sx={{ display: 'flex', alignItems: 'center', gap: 2 }}>
                <Avatar sx={{ bgcolor: 'secondary.main' }}>
                  <Person />
                </Avatar>
                <Box>
                  <Typography variant="subtitle1" fontWeight={600}>
                    {slotInfo.dentistName}
                  </Typography>
                </Box>
              </Box>
            </CardContent>
          </Card>
        )}

        {/* Request Form */}
        <form onSubmit={handleSubmit}>
          <Card elevation={1} sx={{ mb: 3 }}>
            <CardContent>
              <Typography variant="h6" gutterBottom>
                Información adicional (opcional)
              </Typography>
              
              <TextField
                fullWidth
                label="Motivo de la consulta"
                placeholder="Ej: Limpieza, revisión, dolor en muela..."
                multiline
                rows={4}
                value={reason}
                onChange={(e) => {
                  if (e.target.value.length <= 200) {
                    setReason(e.target.value);
                  }
                }}
                helperText={`${reason.length}/200 caracteres`}
                sx={{ mb: 3 }}
              />

              <FormControlLabel
                control={
                  <Checkbox
                    checked={confirmAttendance}
                    onChange={(e) => setConfirmAttendance(e.target.checked)}
                    required
                  />
                }
                label="Confirmo que asistiré a esta cita"
              />

              <Alert severity="info" sx={{ mt: 2 }}>
                Tu solicitud será revisada por nuestro personal. Normalmente confirmamos en menos de 2 horas.
              </Alert>
            </CardContent>
          </Card>

          {error && (
            <Alert severity="error" sx={{ mb: 3 }}>
              {error}
            </Alert>
          )}

          <Box sx={{ display: 'flex', gap: 2 }}>
            <Button
              type="submit"
              variant="contained"
              size="large"
              fullWidth
              disabled={submitting || !confirmAttendance}
              startIcon={submitting ? <CircularProgress size={20} /> : <Check />}
            >
              {submitting ? 'Enviando...' : 'Enviar solicitud'}
            </Button>
            <Button
              variant="outlined"
              size="large"
              onClick={() => navigate('/availability')}
              disabled={submitting}
            >
              Cancelar
            </Button>
          </Box>
        </form>
      </Container>
    </Box>
  );
};

export default AppointmentRequest;

