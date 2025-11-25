import React, { useState, useEffect } from 'react';
import {
  Box,
  Container,
  Typography,
  FormControl,
  InputLabel,
  Select,
  MenuItem,
  Button,
  Card,
  CardContent,
  CardActionArea,
  Chip,
  CircularProgress,
  Alert,
  Paper,
  ToggleButtonGroup,
  ToggleButton,
  useTheme,
  useMediaQuery,
  Fab,
  Stack,
} from '@mui/material';
import {
  CalendarToday,
  Person,
  AccessTime,
  Check,
  NavigateBefore,
  NavigateNext,
} from '@mui/icons-material';
import { useNavigate } from 'react-router-dom';
import AppHeader from '../components/AppHeader';
import apiClient from '../api/client';
import { format, addDays, startOfWeek, endOfWeek, addWeeks } from 'date-fns';
import { es } from 'date-fns/locale';

/**
 * Availability Page - Calendar UI
 * Story 3.2: Interactive Calendar UI (React)
 * 
 * Features:
 * - Week/Month view toggle
 * - Dentist filter
 * - Available slots visualization
 * - Slot selection with FAB
 * - Mobile responsive
 */

interface Dentist {
  id: string;
  name: string;
  specialty: string;
  photoUrl?: string;
}

interface Slot {
  id: string;
  dentistId: string;
  dentistName: string;
  date: string;
  startTime: string;
  endTime: string;
  status: 'available' | 'booked' | 'blocked';
  duration: number;
}

const Availability: React.FC = () => {
  const theme = useTheme();
  const isMobile = useMediaQuery(theme.breakpoints.down('md'));
  const navigate = useNavigate();

  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [dentists, setDentists] = useState<Dentist[]>([]);
  const [slots, setSlots] = useState<Slot[]>([]);
  const [selectedDentist, setSelectedDentist] = useState<string>('all');
  const [selectedSlot, setSelectedSlot] = useState<Slot | null>(null);
  const [viewMode, setViewMode] = useState<'week' | 'day'>('week');
  const [currentWeekStart, setCurrentWeekStart] = useState(() => startOfWeek(new Date(), { weekStartsOn: 1 }));

  // Fetch availability
  const fetchAvailability = async () => {
    setLoading(true);
    setError(null);
    try {
      const startDate = format(currentWeekStart, 'yyyy-MM-dd');
      const endDate = format(addDays(currentWeekStart, viewMode === 'week' ? 6 : 0), 'yyyy-MM-dd');
      
      const params: any = {
        startDate,
        endDate,
      };
      
      if (selectedDentist !== 'all') {
        params.dentistId = selectedDentist;
      }
      
      const response = await apiClient.get('/calendar/availability', { params });
      setSlots(response.data.slots || []);
      setDentists(response.data.dentists || []);
    } catch (err: any) {
      console.error('Error fetching availability:', err);
      setError(err.response?.data?.error || 'Error al cargar disponibilidad');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchAvailability();
  }, [currentWeekStart, selectedDentist, viewMode]);

  // Navigate to previous/next week
  const handlePreviousWeek = () => {
    setCurrentWeekStart(prev => addWeeks(prev, -1));
  };

  const handleNextWeek = () => {
    setCurrentWeekStart(prev => addWeeks(prev, 1));
  };

  const handleToday = () => {
    setCurrentWeekStart(startOfWeek(new Date(), { weekStartsOn: 1 }));
  };

  const handleSlotSelect = (slot: Slot) => {
    setSelectedSlot(slot);
  };

  const handleRequestAppointment = () => {
    if (selectedSlot) {
      navigate(`/request?slotId=${selectedSlot.id}`);
    }
  };

  // Group slots by date
  const slotsByDate = slots.reduce((acc, slot) => {
    if (!acc[slot.date]) {
      acc[slot.date] = [];
    }
    acc[slot.date].push(slot);
    return acc;
  }, {} as Record<string, Slot[]>);

  // Get dates for current view
  const getDatesForView = () => {
    const dates: Date[] = [];
    const count = viewMode === 'week' ? 7 : 1;
    for (let i = 0; i < count; i++) {
      dates.push(addDays(currentWeekStart, i));
    }
    return dates;
  };

  const dates = getDatesForView();

  return (
    <Box sx={{ display: 'flex', flexDirection: 'column', minHeight: '100vh' }}>
      <AppHeader />

      <Container maxWidth="xl" sx={{ mt: 4, mb: 8, flex: 1 }}>
        {/* Header */}
        <Box sx={{ mb: 4 }}>
          <Typography variant="h4" gutterBottom fontWeight={700}>
            Disponibilidad de Citas
          </Typography>
          <Typography variant="body2" color="text.secondary">
            Selecciona un horario disponible para solicitar tu cita
          </Typography>
        </Box>

        {/* Controls */}
        <Paper elevation={1} sx={{ p: 2, mb: 3 }}>
          <Box sx={{ display: 'grid', gridTemplateColumns: { xs: '1fr', md: '1fr 400px 150px' }, gap: 2, alignItems: 'center' }}>
            {/* Date Navigation */}
            <Box sx={{ display: 'flex', alignItems: 'center', gap: 1 }}>
              <Button
                variant="outlined"
                size="small"
                onClick={handlePreviousWeek}
                startIcon={<NavigateBefore />}
              >
                {isMobile ? '' : 'Anterior'}
              </Button>
              <Button variant="outlined" size="small" onClick={handleToday}>
                Hoy
              </Button>
              <Button
                variant="outlined"
                size="small"
                onClick={handleNextWeek}
                endIcon={<NavigateNext />}
              >
                {isMobile ? '' : 'Siguiente'}
              </Button>
              <Typography variant="subtitle2" sx={{ ml: 2 }}>
                {format(currentWeekStart, 'MMMM yyyy', { locale: es })}
              </Typography>
            </Box>

            {/* Dentist Filter */}
            <FormControl fullWidth size="small">
              <InputLabel>Dentista</InputLabel>
              <Select
                value={selectedDentist}
                label="Dentista"
                onChange={(e) => setSelectedDentist(e.target.value)}
              >
                <MenuItem value="all">Todos los dentistas</MenuItem>
                {dentists.map((dentist) => (
                  <MenuItem key={dentist.id} value={dentist.id}>
                    {dentist.name} - {dentist.specialty}
                  </MenuItem>
                ))}
              </Select>
            </FormControl>

            {/* View Toggle */}
            <ToggleButtonGroup
              value={viewMode}
              exclusive
              onChange={(_, newMode) => newMode && setViewMode(newMode)}
              fullWidth
              size="small"
            >
              <ToggleButton value="week">Semana</ToggleButton>
              <ToggleButton value="day">Día</ToggleButton>
            </ToggleButtonGroup>
          </Box>
        </Paper>

        {/* Loading */}
        {loading && (
          <Box sx={{ textAlign: 'center', py: 8 }}>
            <CircularProgress />
            <Typography variant="body2" color="text.secondary" sx={{ mt: 2 }}>
              Cargando disponibilidad...
            </Typography>
          </Box>
        )}

        {/* Error */}
        {error && (
          <Alert severity="error" sx={{ mb: 3 }}>
            {error}
          </Alert>
        )}

        {/* Calendar Grid */}
        {!loading && !error && (
          <>
            {slots.length > 0 ? (
              <Box sx={{ display: 'grid', gridTemplateColumns: viewMode === 'week' ? { xs: '1fr', sm: 'repeat(2, 1fr)', md: 'repeat(7, 1fr)' } : '1fr', gap: 2 }}>
                {dates.map((date) => {
                  const dateStr = format(date, 'yyyy-MM-dd');
                  const daySlots = slotsByDate[dateStr] || [];
                  const isToday = format(date, 'yyyy-MM-dd') === format(new Date(), 'yyyy-MM-dd');

                  return (
                    <Box key={dateStr}>
                      <Paper
                        elevation={isToday ? 3 : 1}
                        sx={{
                          p: 2,
                          bgcolor: isToday ? 'primary.50' : 'background.paper',
                          borderTop: isToday ? `3px solid ${theme.palette.primary.main}` : 'none',
                        }}
                      >
                        {/* Day Header */}
                        <Typography variant="subtitle2" fontWeight={600} gutterBottom>
                          {format(date, 'EEEE', { locale: es })}
                        </Typography>
                        <Typography variant="caption" color="text.secondary" gutterBottom>
                          {format(date, 'dd MMM', { locale: es })}
                        </Typography>

                        {/* Slots */}
                        <Box sx={{ mt: 2 }}>
                          {daySlots.length > 0 ? (
                            daySlots.map((slot) => (
                              <Card
                                key={slot.id}
                                sx={{
                                  mb: 1,
                                  bgcolor:
                                    selectedSlot?.id === slot.id
                                      ? 'primary.light'
                                      : slot.status === 'available'
                                      ? 'success.50'
                                      : 'grey.200',
                                  border: selectedSlot?.id === slot.id ? 2 : 1,
                                  borderColor: selectedSlot?.id === slot.id ? 'primary.main' : 'transparent',
                                }}
                                elevation={selectedSlot?.id === slot.id ? 3 : 0}
                              >
                                <CardActionArea
                                  onClick={() => slot.status === 'available' && handleSlotSelect(slot)}
                                  disabled={slot.status !== 'available'}
                                  sx={{ p: 1.5 }}
                                >
                                  <Box sx={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between' }}>
                                    <Box>
                                      <Typography variant="body2" fontWeight={600}>
                                        {slot.startTime}
                                      </Typography>
                                      <Typography variant="caption" color="text.secondary">
                                        {slot.dentistName}
                                      </Typography>
                                    </Box>
                                    {selectedSlot?.id === slot.id && (
                                      <Check color="primary" />
                                    )}
                                  </Box>
                                </CardActionArea>
                              </Card>
                            ))
                          ) : (
                            <Typography variant="caption" color="text.secondary">
                              Sin horarios
                            </Typography>
                          )}
                        </Box>
                      </Paper>
                    </Box>
                  );
                })}
              </Box>
            ) : (
              <Paper elevation={0} sx={{ p: 6, textAlign: 'center', bgcolor: 'grey.50' }}>
                <CalendarToday sx={{ fontSize: 80, color: 'grey.400', mb: 2 }} />
                <Typography variant="h6" gutterBottom>
                  No hay horarios disponibles
                </Typography>
                <Typography variant="body2" color="text.secondary">
                  Intenta con otra semana o dentista
                </Typography>
              </Paper>
            )}
          </>
        )}
      </Container>

      {/* Floating Action Button */}
      {selectedSlot && (
        <Fab
          variant="extended"
          color="primary"
          onClick={handleRequestAppointment}
          sx={{
            position: 'fixed',
            bottom: isMobile ? 80 : 24,
            right: isMobile ? '50%' : 24,
            transform: isMobile ? 'translateX(50%)' : 'none',
          }}
        >
          <Check sx={{ mr: 1 }} />
          Solicitar esta cita
        </Fab>
      )}
    </Box>
  );
};

export default Availability;

