import { Box, Container, Typography, Button, Card, CardContent } from '@mui/material';
import { useNavigate } from 'react-router-dom';
import { useAppDispatch, useAppSelector } from '../store/hooks';
import { logout } from '../store/authSlice';
import CalendarTodayIcon from '@mui/icons-material/CalendarToday';
import PersonIcon from '@mui/icons-material/Person';
import NotificationsIcon from '@mui/icons-material/Notifications';

/**
 * Dashboard Page
 * Main page for authenticated patients
 * 
 * Story 1.7: React Foundation
 */

const Dashboard = () => {
  const dispatch = useAppDispatch();
  const navigate = useNavigate();
  const { user } = useAppSelector((state) => state.auth);

  const handleLogout = async () => {
    await dispatch(logout());
    navigate('/login');
  };

  return (
    <Box sx={{ minHeight: '100vh', bgcolor: 'background.default', py: 4 }}>
      <Container maxWidth="lg">
        {/* Header */}
        <Box sx={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', mb: 4 }}>
          <Box>
            <Typography variant="h4" gutterBottom>
              ¡Bienvenido, {user?.fullName}!
            </Typography>
            <Typography variant="body1" color="text.secondary">
              {user?.email} | {user?.role}
            </Typography>
          </Box>
          <Button variant="outlined" onClick={handleLogout}>
            Cerrar Sesión
          </Button>
        </Box>

        {/* Quick actions */}
        <Box sx={{ display: 'grid', gridTemplateColumns: { xs: '1fr', md: 'repeat(3, 1fr)' }, gap: 3 }}>
          <Card sx={{ height: '100%', cursor: 'pointer' }}>
            <CardContent sx={{ textAlign: 'center', py: 4 }}>
              <CalendarTodayIcon sx={{ fontSize: 48, color: 'primary.main', mb: 2 }} />
              <Typography variant="h6" gutterBottom>
                Reservar Cita
              </Typography>
              <Typography variant="body2" color="text.secondary">
                Agenda una cita con tu dentista
              </Typography>
            </CardContent>
          </Card>

          <Card sx={{ height: '100%', cursor: 'pointer' }}>
            <CardContent sx={{ textAlign: 'center', py: 4 }}>
              <PersonIcon sx={{ fontSize: 48, color: 'primary.main', mb: 2 }} />
              <Typography variant="h6" gutterBottom>
                Mi Perfil
              </Typography>
              <Typography variant="body2" color="text.secondary">
                Ver y editar tu información
              </Typography>
            </CardContent>
          </Card>

          <Card sx={{ height: '100%', cursor: 'pointer' }}>
            <CardContent sx={{ textAlign: 'center', py: 4 }}>
              <NotificationsIcon sx={{ fontSize: 48, color: 'primary.main', mb: 2 }} />
              <Typography variant="h6" gutterBottom>
                Notificaciones
              </Typography>
              <Typography variant="body2" color="text.secondary">
                Ver tus notificaciones
              </Typography>
            </CardContent>
          </Card>
        </Box>

        {/* Upcoming appointments placeholder */}
        <Box sx={{ mt: 4 }}>
          <Typography variant="h5" gutterBottom>
            Próximas Citas
          </Typography>
          <Card>
            <CardContent>
              <Typography variant="body1" color="text.secondary" textAlign="center" py={4}>
                No tienes citas programadas
              </Typography>
            </CardContent>
          </Card>
        </Box>
      </Container>
    </Box>
  );
};

export default Dashboard;

