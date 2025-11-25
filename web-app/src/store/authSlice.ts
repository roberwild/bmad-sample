import { createSlice, createAsyncThunk } from '@reduxjs/toolkit';
import type { PayloadAction } from '@reduxjs/toolkit';
import authService from '../api/authService';
import type { RegisterRequest, LoginRequest, AuthResponse } from '../api/authService';

/**
 * Authentication Redux Slice
 * Manages authentication state (user, tokens, loading, errors)
 * 
 * Story 1.7: React Foundation
 * Story 2.1: Patient Registration
 * Story 2.2: Patient Login
 */

interface User {
  id: string;
  email: string;
  fullName: string;
  phone: string;
  role: 'PATIENT' | 'STAFF' | 'ADMIN';
  status: 'ACTIVE' | 'UNVERIFIED' | 'SUSPENDED' | 'DELETED';
}

interface AuthState {
  user: User | null;
  accessToken: string | null;
  refreshToken: string | null;
  isAuthenticated: boolean;
  isLoading: boolean;
  error: string | null;
  rememberMe: boolean;
}

// Helper functions for storage (localStorage vs sessionStorage based on rememberMe)
const getStoredValue = (key: string): string | null => {
  return localStorage.getItem(key) || sessionStorage.getItem(key);
};

const setStoredValue = (key: string, value: string, remember: boolean) => {
  if (remember) {
    localStorage.setItem(key, value);
    sessionStorage.removeItem(key); // Remove from sessionStorage if exists
  } else {
    sessionStorage.setItem(key, value);
    localStorage.removeItem(key); // Remove from localStorage if exists
  }
};

const removeStoredValue = (key: string) => {
  localStorage.removeItem(key);
  sessionStorage.removeItem(key);
};

// Initial state - Check both localStorage and sessionStorage for persisted auth
const storedUser = getStoredValue('user');
const storedAccessToken = getStoredValue('accessToken');
const storedRefreshToken = getStoredValue('refreshToken');
const storedRememberMe = getStoredValue('rememberMe') === 'true';

const initialState: AuthState = {
  user: storedUser ? JSON.parse(storedUser) : null,
  accessToken: storedAccessToken,
  refreshToken: storedRefreshToken,
  isAuthenticated: !!storedAccessToken,
  isLoading: false,
  error: null,
  rememberMe: storedRememberMe,
};

// Async thunks

/**
 * Register new patient
 */
export const register = createAsyncThunk<AuthResponse, RegisterRequest>(
  'auth/register',
  async (data, { rejectWithValue }) => {
    try {
      const response = await authService.register(data);
      return response;
    } catch (error: any) {
      return rejectWithValue(
        error.response?.data?.error || 'Error al registrar usuario'
      );
    }
  }
);

/**
 * Login user
 */
export const login = createAsyncThunk<AuthResponse, LoginRequest>(
  'auth/login',
  async (data, { rejectWithValue }) => {
    try {
      const response = await authService.login(data);
      return response;
    } catch (error: any) {
      return rejectWithValue(
        error.response?.data?.error || 'Email o contraseña incorrectos'
      );
    }
  }
);

/**
 * Logout user
 */
export const logout = createAsyncThunk('auth/logout', async (_, { rejectWithValue }) => {
  try {
    await authService.logout();
  } catch (error: any) {
    // Even if API call fails, clear local state
    console.error('Logout error:', error);
  }
});

/**
 * Validate token
 */
export const validateToken = createAsyncThunk('auth/validate', async (_, { rejectWithValue }) => {
  try {
    const response = await authService.validateToken();
    return response;
  } catch (error: any) {
    return rejectWithValue('Token inválido o expirado');
  }
});

// Auth slice
const authSlice = createSlice({
  name: 'auth',
  initialState,
  reducers: {
    // Clear error
    clearError: (state) => {
      state.error = null;
    },
    // Set user (used after token refresh)
    setUser: (state, action: PayloadAction<User>) => {
      state.user = action.payload;
      state.isAuthenticated = true;
      setStoredValue('user', JSON.stringify(action.payload), state.rememberMe);
    },
    // Clear auth state
    clearAuth: (state) => {
      state.user = null;
      state.accessToken = null;
      state.refreshToken = null;
      state.isAuthenticated = false;
      state.error = null;
      state.rememberMe = false;
      removeStoredValue('user');
      removeStoredValue('accessToken');
      removeStoredValue('refreshToken');
      removeStoredValue('rememberMe');
    },
  },
  extraReducers: (builder) => {
    // Register
    builder
      .addCase(register.pending, (state) => {
        state.isLoading = true;
        state.error = null;
      })
      .addCase(register.fulfilled, (state, action) => {
        state.isLoading = false;
        state.user = action.payload.user;
        state.accessToken = action.payload.accessToken;
        state.refreshToken = action.payload.refreshToken;
        state.isAuthenticated = true;
        state.rememberMe = true; // Default to true for registration
        
        // Persist to localStorage (always remember on registration)
        setStoredValue('user', JSON.stringify(action.payload.user), true);
        setStoredValue('accessToken', action.payload.accessToken, true);
        setStoredValue('refreshToken', action.payload.refreshToken, true);
        setStoredValue('rememberMe', 'true', true);
      })
      .addCase(register.rejected, (state, action) => {
        state.isLoading = false;
        state.error = action.payload as string;
      });

    // Login
    builder
      .addCase(login.pending, (state) => {
        state.isLoading = true;
        state.error = null;
      })
      .addCase(login.fulfilled, (state, action) => {
        state.isLoading = false;
        state.user = action.payload.user;
        state.accessToken = action.payload.accessToken;
        state.refreshToken = action.payload.refreshToken;
        state.isAuthenticated = true;
        
        // Get rememberMe from action.meta.arg (passed from login component)
        const rememberMe = (action.meta.arg as LoginRequest).rememberMe ?? true;
        state.rememberMe = rememberMe;
        
        // Persist to localStorage or sessionStorage based on rememberMe
        setStoredValue('user', JSON.stringify(action.payload.user), rememberMe);
        setStoredValue('accessToken', action.payload.accessToken, rememberMe);
        setStoredValue('refreshToken', action.payload.refreshToken, rememberMe);
        setStoredValue('rememberMe', String(rememberMe), rememberMe);
      })
      .addCase(login.rejected, (state, action) => {
        state.isLoading = false;
        state.error = action.payload as string;
      });

    // Logout
    builder
      .addCase(logout.pending, (state) => {
        state.isLoading = true;
      })
      .addCase(logout.fulfilled, (state) => {
        state.user = null;
        state.accessToken = null;
        state.refreshToken = null;
        state.isAuthenticated = false;
        state.isLoading = false;
        state.error = null;
        state.rememberMe = false;
        
        // Clear storage
        removeStoredValue('user');
        removeStoredValue('accessToken');
        removeStoredValue('refreshToken');
        removeStoredValue('rememberMe');
      })
      .addCase(logout.rejected, (state) => {
        // Clear state even if API call fails
        state.user = null;
        state.accessToken = null;
        state.refreshToken = null;
        state.isAuthenticated = false;
        state.isLoading = false;
        state.rememberMe = false;
        
        removeStoredValue('user');
        removeStoredValue('accessToken');
        removeStoredValue('refreshToken');
        removeStoredValue('rememberMe');
      });

    // Validate token
    builder
      .addCase(validateToken.pending, (state) => {
        state.isLoading = true;
      })
      .addCase(validateToken.fulfilled, (state, action) => {
        state.isLoading = false;
        if (!action.payload.valid) {
          // Token invalid - clear auth
          state.user = null;
          state.accessToken = null;
          state.refreshToken = null;
          state.isAuthenticated = false;
          state.rememberMe = false;
          removeStoredValue('user');
          removeStoredValue('accessToken');
          removeStoredValue('refreshToken');
          removeStoredValue('rememberMe');
        }
      })
      .addCase(validateToken.rejected, (state) => {
        state.isLoading = false;
        state.user = null;
        state.accessToken = null;
        state.refreshToken = null;
        state.isAuthenticated = false;
        state.rememberMe = false;
        removeStoredValue('user');
        removeStoredValue('accessToken');
        removeStoredValue('refreshToken');
        removeStoredValue('rememberMe');
      });
  },
});

export const { clearError, setUser, clearAuth } = authSlice.actions;
export default authSlice.reducer;

