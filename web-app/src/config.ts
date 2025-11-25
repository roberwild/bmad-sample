/**
 * Application Configuration
 * Centralized configuration for the web app
 * 
 * Story 1.7: React Foundation
 */

export const config = {
  // API Configuration
  apiBaseUrl: import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api/v1',
  
  // Environment
  env: import.meta.env.MODE || 'development',
  isDevelopment: import.meta.env.MODE === 'development',
  isProduction: import.meta.env.MODE === 'production',
  
  // Feature Flags
  enableAnalytics: false,
  enableDebugLogs: import.meta.env.MODE === 'development',
  
  // App Info
  appName: 'DentalBooking',
  appVersion: '1.0.0-SNAPSHOT',
};

export default config;

