import { configureStore } from '@reduxjs/toolkit';
import authReducer from './authSlice';

/**
 * Redux Store Configuration
 * Includes: auth slice
 * 
 * Story 1.7: React Foundation
 */

export const store = configureStore({
  reducer: {
    auth: authReducer,
    // Add more slices here as needed:
    // appointments: appointmentsReducer,
    // calendar: calendarReducer,
    // notifications: notificationsReducer,
  },
  middleware: (getDefaultMiddleware) =>
    getDefaultMiddleware({
      serializableCheck: {
        // Ignore these action types for serializable check
        ignoredActions: ['auth/register/fulfilled', 'auth/login/fulfilled'],
      },
    }),
});

// Infer types from store
export type RootState = ReturnType<typeof store.getState>;
export type AppDispatch = typeof store.dispatch;

