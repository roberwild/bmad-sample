import { createTheme } from '@mui/material/styles';

/**
 * DentalBooking Theme Configuration
 * Colors from UX Design Specification
 * - Primary: Pastel Blue (#B0C4DE) - Trust, professionalism
 * - Secondary: Pastel Green (#C1E1C1) - Health, wellness
 * - Accent: Soft Coral (#F08080) - Call-to-action
 * 
 * Story 1.7: React Foundation
 */

const theme = createTheme({
  palette: {
    primary: {
      main: '#B0C4DE', // Pastel Blue
      light: '#D4E2F0',
      dark: '#8AA8C8',
      contrastText: '#1A1A1A',
    },
    secondary: {
      main: '#C1E1C1', // Pastel Green
      light: '#E0F0E0',
      dark: '#9FCC9F',
      contrastText: '#1A1A1A',
    },
    error: {
      main: '#F08080', // Soft Coral (for errors)
      light: '#FFB3B3',
      dark: '#CC6666',
    },
    warning: {
      main: '#FFD700', // Gold (for warnings)
    },
    success: {
      main: '#90EE90', // Light Green
    },
    background: {
      default: '#FAFAFA', // Soft off-white
      paper: '#FFFFFF',
    },
    text: {
      primary: '#1A1A1A', // Near-black for readability
      secondary: '#666666',
    },
  },
  typography: {
    fontFamily: '"Inter", "Roboto", "Helvetica", "Arial", sans-serif',
    h1: {
      fontSize: '2.5rem',
      fontWeight: 600,
      color: '#1A1A1A',
    },
    h2: {
      fontSize: '2rem',
      fontWeight: 600,
      color: '#1A1A1A',
    },
    h3: {
      fontSize: '1.75rem',
      fontWeight: 500,
      color: '#1A1A1A',
    },
    h4: {
      fontSize: '1.5rem',
      fontWeight: 500,
      color: '#1A1A1A',
    },
    h5: {
      fontSize: '1.25rem',
      fontWeight: 500,
      color: '#1A1A1A',
    },
    h6: {
      fontSize: '1rem',
      fontWeight: 500,
      color: '#1A1A1A',
    },
    body1: {
      fontSize: '1rem',
      lineHeight: 1.6,
    },
    body2: {
      fontSize: '0.875rem',
      lineHeight: 1.5,
    },
    button: {
      textTransform: 'none', // No uppercase buttons
      fontWeight: 500,
    },
  },
  shape: {
    borderRadius: 12, // Rounded corners for friendly feel
  },
  components: {
    MuiButton: {
      styleOverrides: {
        root: {
          borderRadius: 12,
          padding: '10px 24px',
          fontSize: '1rem',
          boxShadow: 'none',
          '&:hover': {
            boxShadow: '0 4px 8px rgba(0,0,0,0.1)',
          },
        },
        contained: {
          backgroundColor: '#B0C4DE',
          color: '#1A1A1A',
          '&:hover': {
            backgroundColor: '#8AA8C8',
          },
        },
      },
    },
    MuiTextField: {
      styleOverrides: {
        root: {
          '& .MuiOutlinedInput-root': {
            borderRadius: 12,
          },
        },
      },
    },
    MuiCard: {
      styleOverrides: {
        root: {
          borderRadius: 16,
          boxShadow: '0 2px 12px rgba(0,0,0,0.08)',
        },
      },
    },
    MuiAppBar: {
      styleOverrides: {
        root: {
          boxShadow: '0 2px 8px rgba(0,0,0,0.08)',
        },
      },
    },
  },
});

export default theme;

