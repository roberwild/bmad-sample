import React, { useEffect, useState } from 'react';
import {
  Box,
  Container,
  Typography,
  Card,
  CardContent,
  CardActionArea,
  Button,
  Avatar,
  Chip,
  useTheme,
  useMediaQuery,
  Skeleton,
  Paper,
  Stack,
} from '@mui/material';
import {
  CalendarToday,
  EventNote,
  Person,
  Add as AddIcon,
  Event as EventIcon,
} from '@mui/icons-material';
import { useNavigate } from 'react-router-dom';
import { useAppSelector } from '../store/hooks';
import AppHeader from '../components/AppHeader';
import axios from 'axios';

/**
 * Dashboard Complete
 * Story 2.4: Patient Dashboard Landing Page
 * 
 * Features:
 * - Personalized greeting
 * - Quick action cards (Solicitar cita, Mis citas, Mi perfil)
 * - Upcoming appointments (next 3)
 * - Empty state if no appointments
 * - Mobile responsive
 */

interface Appointment {
  id: string;
  date: string;
  time: string;
  dentist: string;
  status: 'confirmed' | 'pending' | 'cancelled';
}

const DashboardComplete: React.FC = () => {
  const theme = useTheme();
  const isMobile = useMediaQuery(theme.breakpoints.down('md'));
  const navigate = useNavigate();
  const { user } = useAppSelector((state) => state.auth);

  const [loading, setLoading] = useState(false);
  const [upcomingAppointments, setUpcomingAppointments] = useState<Appointment[]>([]);

  // Get first name from full name
  const firstName = user?.fullName?.split(' ')[0] || 'Usuario';

  // Get current date
  const currentDate = new Date().toLocaleDateString('es-ES', {
    weekday: 'long',
    year: 'numeric',
    month: 'long',
    day: 'numeric',
  });

  // Mock data for appointments (TODO: Replace with real API call)
  useEffect(() => {
    // Simulate API call
    setLoading(true);
    setTimeout(() => {
      // Mock empty for now - will be populated when appointment service exists
      setUpcomingAppointments([]);
      setLoading(false);
    }, 500);
  }, []);

  // Quick action cards data
  const quickActions = [
    {
      title: 'Solicitar Cita',
      icon: <CalendarToday sx={{ fontSize: 40 }} />,
      color: theme.palette.primary.main,
      gradient: `linear-gradient(135deg, ${theme.palette.primary.main} 0%, ${theme.palette.primary.dark} 100%)`,
      onClick: () => navigate('/availability'),
    },
    {
      title: 'Mis Citas',
      icon: <EventNote sx={{ fontSize: 40 }} />,
      color: theme.palette.success.main,
      gradient: `linear-gradient(135deg, ${theme.palette.success.main} 0%, ${theme.palette.success.dark} 100%)`,
      badge: upcomingAppointments.length > 0 ? upcomingAppointments.length : undefined,
      onClick: () => navigate('/appointments'),
    },
    {
      title: 'Mi Perfil',
      icon: <Person sx={{ fontSize: 40 }} />,
      color: theme.palette.grey[600],
      gradient: `linear-gradient(135deg, ${theme.palette.grey[400]} 0%, ${theme.palette.grey[600]} 100%)`,
      onClick: () => navigate('/profile'),
    },
  ];

  return (
    <Box sx={{ display: 'flex', flexDirection: 'column', minHeight: '100vh' }}>
      <AppHeader />

      <Container maxWidth="lg" sx={{ mt: 4, mb: 4, flex: 1 }}>
        {/* Greeting */}
        <Box sx={{ mb: 4 }}>
          <Typography variant="h4" gutterBottom fontWeight={700}>
            Hola, {firstName} 👋
          </Typography>
          <Typography variant="body2" color="text.secondary">
            {currentDate}
          </Typography>
        </Box>

        {/* Quick Action Cards */}
        <Typography variant="h6" gutterBottom fontWeight={600} sx={{ mb: 2 }}>
          Acciones Rápidas
        </Typography>
        <Box sx={{ display: 'grid', gridTemplateColumns: { xs: '1fr', sm: 'repeat(2, 1fr)', md: 'repeat(3, 1fr)' }, gap: 3, mb: 4 }}>
          {quickActions.map((action, index) => (
            <Card
              key={index}
              elevation={2}
              sx={{
                height: '100%',
                position: 'relative',
                overflow: 'visible',
              }}
            >
              <CardActionArea
                onClick={action.onClick}
                sx={{
                  height: '100%',
                  background: action.gradient,
                  color: 'white',
                  p: 3,
                  display: 'flex',
                  flexDirection: 'column',
                  alignItems: 'flex-start',
                  justifyContent: 'center',
                  minHeight: 160,
                }}
              >
                {action.badge && (
                  <Chip
                    label={action.badge}
                    size="small"
                    sx={{
                      position: 'absolute',
                      top: 12,
                      right: 12,
                      bgcolor: 'rgba(255,255,255,0.9)',
                      color: action.color,
                      fontWeight: 700,
                    }}
                  />
                )}
                <Box sx={{ mb: 2 }}>{action.icon}</Box>
                <Typography variant="h6" fontWeight={600}>
                  {action.title}
                </Typography>
              </CardActionArea>
            </Card>
          ))}
        </Box>

        {/* Upcoming Appointments */}
        <Typography variant="h6" gutterBottom fontWeight={600} sx={{ mb: 2 }}>
          Próximas Citas
        </Typography>

        {loading ? (
          <Stack spacing={2}>
            {[1, 2, 3].map((i) => (
              <Skeleton key={i} variant="rectangular" height={100} />
            ))}
          </Stack>
        ) : upcomingAppointments.length > 0 ? (
          <Stack spacing={2}>
            {upcomingAppointments.slice(0, 3).map((appointment) => (
              <Card key={appointment.id} elevation={1}>
                <CardContent>
                  <Box sx={{ display: 'flex', alignItems: 'center', gap: 2 }}>
                    <Avatar sx={{ bgcolor: 'primary.main' }}>
                      <EventIcon />
                    </Avatar>
                    <Box sx={{ flex: 1 }}>
                      <Typography variant="subtitle1" fontWeight={600}>
                        {appointment.date} - {appointment.time}
                      </Typography>
                      <Typography variant="body2" color="text.secondary">
                        {appointment.dentist}
                      </Typography>
                    </Box>
                    <Chip
                      label={appointment.status === 'confirmed' ? 'Confirmada' : 'Pendiente'}
                      color={appointment.status === 'confirmed' ? 'success' : 'warning'}
                      size="small"
                    />
                    <Button size="small" variant="outlined">
                      Ver Detalles
                    </Button>
                  </Box>
                </CardContent>
              </Card>
            ))}
          </Stack>
        ) : (
          <Paper
            elevation={0}
            sx={{
              p: 6,
              textAlign: 'center',
              bgcolor: 'grey.50',
              borderRadius: 2,
            }}
          >
            <EventNote sx={{ fontSize: 80, color: 'grey.400', mb: 2 }} />
            <Typography variant="h6" gutterBottom>
              No tienes citas próximas
            </Typography>
            <Typography variant="body2" color="text.secondary" sx={{ mb: 3 }}>
              ¡Solicita una cita para cuidar tu salud dental!
            </Typography>
            <Button
              variant="contained"
              startIcon={<AddIcon />}
              onClick={() => navigate('/availability')}
              size="large"
            >
              Solicitar Cita
            </Button>
          </Paper>
        )}
      </Container>

      {/* Mobile Bottom Navigation */}
      {isMobile && (
        <Paper
          elevation={3}
          sx={{
            position: 'fixed',
            bottom: 0,
            left: 0,
            right: 0,
            zIndex: 1000,
          }}
        >
          <Box
            sx={{
              display: 'flex',
              justifyContent: 'space-around',
              py: 1,
            }}
          >
            <Button
              sx={{ flex: 1, flexDirection: 'column' }}
              onClick={() => navigate('/dashboard')}
            >
              <EventNote />
              <Typography variant="caption">Inicio</Typography>
            </Button>
            <Button
              sx={{ flex: 1, flexDirection: 'column' }}
              onClick={() => navigate('/appointments')}
            >
              <EventIcon />
              <Typography variant="caption">Citas</Typography>
            </Button>
            <Button
              sx={{ flex: 1, flexDirection: 'column' }}
              onClick={() => navigate('/availability')}
            >
              <CalendarToday />
              <Typography variant="caption">Agendar</Typography>
            </Button>
            <Button
              sx={{ flex: 1, flexDirection: 'column' }}
              onClick={() => navigate('/profile')}
            >
              <Person />
              <Typography variant="caption">Perfil</Typography>
            </Button>
          </Box>
        </Paper>
      )}
    </Box>
  );
};

export default DashboardComplete;

