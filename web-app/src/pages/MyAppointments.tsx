import React, { useState, useEffect } from 'react';
import {
  Box,
  Container,
  Typography,
  Tabs,
  Tab,
  Card,
  CardContent,
  Chip,
  CircularProgress,
  Alert,
  Button,
  Avatar,
  Paper,
  Stack,
} from '@mui/material';
import {
  Schedule,
  CheckCircle,
  Cancel,
  AccessTime,
  Person,
  CalendarToday,
  EventNote,
} from '@mui/icons-material';
import { useNavigate } from 'react-router-dom';
import AppHeader from '../components/AppHeader';
import apiClient from '../api/client';
import { format, formatDistanceToNow } from 'date-fns';
import { es } from 'date-fns/locale';

/**
 * My Appointments Page
 * Story 4.3: Request Status Tracking
 * 
 * Features:
 * - Tabs: Pendientes, Confirmadas, Pasadas, Canceladas
 * - Status badges
 * - Request details
 * - Actions
 */

interface AppointmentRequest {
  id: string;
  patientId: string;
  dentistId: string;
  dentistName: string;
  date: string;
  startTime: string;
  endTime: string;
  reason?: string;
  status: 'pending' | 'confirmed' | 'rejected' | 'cancelled';
  rejectionReason?: string;
  createdAt: string;
}

const MyAppointments: React.FC = () => {
  const navigate = useNavigate();
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [requests, setRequests] = useState<AppointmentRequest[]>([]);
  const [currentTab, setCurrentTab] = useState(0);

  // Fetch appointments
  const fetchAppointments = async () => {
    setLoading(true);
    setError(null);
    try {
      const response = await apiClient.get('/appointments/my-appointments');
      setRequests(response.data.requests || []);
    } catch (err: any) {
      console.error('Error fetching appointments:', err);
      setError(err.response?.data?.error || 'Error al cargar citas');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchAppointments();
  }, []);

  // Filter requests by status
  const pendingRequests = requests.filter((r) => r.status === 'pending');
  const confirmedRequests = requests.filter((r) => r.status === 'confirmed');
  const cancelledRequests = requests.filter((r) => r.status === 'rejected' || r.status === 'cancelled');

  // Get status config
  const getStatusConfig = (status: string) => {
    switch (status) {
      case 'pending':
        return {
          label: 'Pendiente de validación',
          color: 'warning' as const,
          icon: <Schedule />,
        };
      case 'confirmed':
        return {
          label: 'Confirmada',
          color: 'success' as const,
          icon: <CheckCircle />,
        };
      case 'rejected':
        return {
          label: 'Rechazada',
          color: 'error' as const,
          icon: <Cancel />,
        };
      case 'cancelled':
        return {
          label: 'Cancelada',
          color: 'default' as const,
          icon: <Cancel />,
        };
      default:
        return {
          label: status,
          color: 'default' as const,
          icon: <AccessTime />,
        };
    }
  };

  // Render appointment card
  const renderRequestCard = (request: AppointmentRequest) => {
    const statusConfig = getStatusConfig(request.status);
    const requestDate = new Date(`${request.date}T${request.startTime}`);
    const isPast = requestDate < new Date();

    return (
      <Card key={request.id} elevation={2} sx={{ width: '100%' }}>
          <CardContent>
            {/* Status Badge */}
            <Box sx={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', mb: 2 }}>
              <Chip
                label={statusConfig.label}
                color={statusConfig.color}
                size="small"
                icon={statusConfig.icon}
              />
              <Typography variant="caption" color="text.secondary">
                Solicitada {formatDistanceToNow(new Date(request.createdAt), { addSuffix: true, locale: es })}
              </Typography>
            </Box>

            {/* Date & Time */}
            <Box sx={{ display: 'flex', alignItems: 'center', gap: 1, mb: 2 }}>
              <CalendarToday fontSize="small" color="primary" />
              <Box>
                <Typography variant="subtitle1" fontWeight={600}>
                  {format(new Date(request.date), "EEEE, d 'de' MMMM", { locale: es })}
                </Typography>
                <Typography variant="body2" color="text.secondary">
                  {request.startTime} - {request.endTime}
                </Typography>
              </Box>
            </Box>

            {/* Dentist */}
            <Box sx={{ display: 'flex', alignItems: 'center', gap: 1, mb: 2 }}>
              <Person fontSize="small" color="action" />
              <Typography variant="body2">
                {request.dentistName}
              </Typography>
            </Box>

            {/* Reason */}
            {request.reason && (
              <Box sx={{ mb: 2 }}>
                <Typography variant="caption" color="text.secondary">
                  Motivo:
                </Typography>
                <Typography variant="body2">
                  {request.reason}
                </Typography>
              </Box>
            )}

            {/* Rejection Reason */}
            {request.rejectionReason && (
              <Alert severity="error" sx={{ mt: 2 }}>
                <Typography variant="caption" fontWeight={600}>
                  Motivo de rechazo:
                </Typography>
                <Typography variant="body2">
                  {request.rejectionReason}
                </Typography>
              </Alert>
            )}

            {/* Actions for confirmed */}
            {request.status === 'confirmed' && !isPast && (
              <Box sx={{ display: 'flex', gap: 1, mt: 2 }}>
                <Button size="small" variant="outlined" fullWidth>
                  Agregar a calendario
                </Button>
                <Button size="small" variant="outlined" fullWidth>
                  Ver ubicación
                </Button>
              </Box>
            )}
          </CardContent>
        </Card>
    );
  };

  return (
    <Box sx={{ display: 'flex', flexDirection: 'column', minHeight: '100vh' }}>
      <AppHeader />

      <Container maxWidth="lg" sx={{ mt: 4, mb: 8 }}>
        {/* Header */}
        <Box sx={{ mb: 4 }}>
          <Typography variant="h4" gutterBottom fontWeight={700}>
            Mis Citas
          </Typography>
          <Typography variant="body2" color="text.secondary">
            Gestiona tus solicitudes y citas confirmadas
          </Typography>
        </Box>

        {/* Tabs */}
        <Paper elevation={1} sx={{ mb: 3 }}>
          <Tabs value={currentTab} onChange={(_, newValue) => setCurrentTab(newValue)}>
            <Tab
              label={`Pendientes${pendingRequests.length > 0 ? ` (${pendingRequests.length})` : ''}`}
              icon={<Badge count={pendingRequests.length} />}
            />
            <Tab
              label={`Confirmadas${confirmedRequests.length > 0 ? ` (${confirmedRequests.length})` : ''}`}
              icon={<Badge count={confirmedRequests.length} />}
            />
            <Tab
              label={`Canceladas${cancelledRequests.length > 0 ? ` (${cancelledRequests.length})` : ''}`}
            />
          </Tabs>
        </Paper>

        {/* Loading */}
        {loading && (
          <Box sx={{ textAlign: 'center', py: 8 }}>
            <CircularProgress />
            <Typography variant="body2" color="text.secondary" sx={{ mt: 2 }}>
              Cargando citas...
            </Typography>
          </Box>
        )}

        {/* Error */}
        {error && (
          <Alert severity="error" sx={{ mb: 3 }}>
            {error}
          </Alert>
        )}

        {/* Content */}
        {!loading && !error && (
          <>
            {/* Pending Tab */}
            {currentTab === 0 && (
              <Box sx={{ display: 'grid', gridTemplateColumns: { xs: '1fr', md: 'repeat(2, 1fr)' }, gap: 2 }}>
                {pendingRequests.length > 0 ? (
                  pendingRequests.map(renderRequestCard)
                ) : (
                  <Box sx={{ gridColumn: '1 / -1' }}>
                    <EmptyState
                      icon={<EventNote />}
                      title="No tienes solicitudes pendientes"
                      description="Tus nuevas solicitudes aparecerán aquí"
                      action={
                        <Button
                          variant="contained"
                          onClick={() => navigate('/availability')}
                        >
                          Solicitar una cita
                        </Button>
                      }
                    />
                  </Box>
                )}
              </Box>
            )}

            {/* Confirmed Tab */}
            {currentTab === 1 && (
              <Box sx={{ display: 'grid', gridTemplateColumns: { xs: '1fr', md: 'repeat(2, 1fr)' }, gap: 2 }}>
                {confirmedRequests.length > 0 ? (
                  confirmedRequests.map(renderRequestCard)
                ) : (
                  <Box sx={{ gridColumn: '1 / -1' }}>
                    <EmptyState
                      icon={<CheckCircle />}
                      title="No tienes citas confirmadas"
                      description="Las citas confirmadas aparecerán aquí"
                      action={
                        <Button
                          variant="contained"
                          onClick={() => navigate('/availability')}
                        >
                          Solicitar una cita
                        </Button>
                      }
                    />
                  </Box>
                )}
              </Box>
            )}

            {/* Cancelled Tab */}
            {currentTab === 2 && (
              <Box sx={{ display: 'grid', gridTemplateColumns: { xs: '1fr', md: 'repeat(2, 1fr)' }, gap: 2 }}>
                {cancelledRequests.length > 0 ? (
                  cancelledRequests.map(renderRequestCard)
                ) : (
                  <Box sx={{ gridColumn: '1 / -1' }}>
                    <EmptyState
                      icon={<Cancel />}
                      title="No tienes citas canceladas"
                      description="Las citas canceladas o rechazadas aparecerán aquí"
                    />
                  </Box>
                )}
              </Box>
            )}
          </>
        )}
      </Container>
    </Box>
  );
};

// Helper component for badge
const Badge: React.FC<{ count: number }> = ({ count }) => {
  if (count === 0) return null;
  return (
    <Chip
      label={count}
      size="small"
      color="primary"
      sx={{ ml: 1, height: 20, fontSize: '0.75rem' }}
    />
  );
};

// Empty state component
const EmptyState: React.FC<{
  icon: React.ReactNode;
  title: string;
  description: string;
  action?: React.ReactNode;
}> = ({ icon, title, description, action }) => {
  return (
    <Paper elevation={0} sx={{ p: 6, textAlign: 'center', bgcolor: 'grey.50' }}>
      <Box sx={{ color: 'grey.400', fontSize: 80, mb: 2 }}>{icon}</Box>
      <Typography variant="h6" gutterBottom>
        {title}
      </Typography>
      <Typography variant="body2" color="text.secondary" sx={{ mb: 3 }}>
        {description}
      </Typography>
      {action}
    </Paper>
  );
};

export default MyAppointments;

