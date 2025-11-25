import apiClient from './client';

/**
 * Authentication Service
 * API calls for user authentication
 * 
 * Story 1.7: React Foundation
 * Story 2.1: Patient Registration
 * Story 2.2: Patient Login
 */

export interface RegisterRequest {
  fullName: string;
  email: string;
  phone: string;
  password: string;
  gdprConsent: boolean;
}

export interface LoginRequest {
  email: string;
  password: string;
  rememberMe: boolean;
}

export interface AuthResponse {
  accessToken: string;
  refreshToken: string;
  tokenType: string;
  expiresIn: number;
  user: {
    id: string;
    email: string;
    fullName: string;
    phone: string;
    role: 'PATIENT' | 'STAFF' | 'ADMIN';
    status: 'ACTIVE' | 'UNVERIFIED' | 'SUSPENDED' | 'DELETED';
  };
}

export interface ValidateTokenResponse {
  valid: boolean;
  user?: {
    id: string;
    email: string;
    role: string;
    status: string;
  };
  error?: string;
}

const authService = {
  /**
   * Register new patient
   * POST /auth/register
   */
  async register(data: RegisterRequest): Promise<AuthResponse> {
    const response = await apiClient.post<AuthResponse>('/auth/register', data);
    return response.data;
  },

  /**
   * Login user
   * POST /auth/login
   */
  async login(data: LoginRequest): Promise<AuthResponse> {
    const response = await apiClient.post<AuthResponse>('/auth/login', data);
    return response.data;
  },

  /**
   * Refresh access token
   * POST /auth/refresh
   */
  async refreshToken(refreshToken: string): Promise<AuthResponse> {
    const response = await apiClient.post<AuthResponse>('/auth/refresh', {
      refreshToken,
    });
    return response.data;
  },

  /**
   * Validate JWT token
   * GET /auth/validate
   */
  async validateToken(): Promise<ValidateTokenResponse> {
    const response = await apiClient.get<ValidateTokenResponse>('/auth/validate');
    return response.data;
  },

  /**
   * Logout user
   * POST /auth/logout
   */
  async logout(): Promise<void> {
    await apiClient.post('/auth/logout');
  },

  /**
   * Forgot password
   * POST /auth/forgot-password
   */
  async forgotPassword(email: string): Promise<{ message: string }> {
    const response = await apiClient.post<{ message: string }>('/auth/forgot-password', {
      email,
    });
    return response.data;
  },
};

export default authService;

