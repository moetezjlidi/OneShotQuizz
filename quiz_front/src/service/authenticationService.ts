import api from './axiosConfig.ts'

const AUTH_URL = '/auth'

interface RegisterRequest {
  username: string
  password: string
  confirmPassword: string
}

interface LoginRequest {
  username: string
  password: string
}

interface AuthResponse {
  token: string
}

interface ChangePasswordRequest {
  username: string
  password: string
  confirmPassword: string
}

// Register a new user
export const register = async (request: RegisterRequest): Promise<AuthResponse> => {
  const response = await api.post<AuthResponse>(`${AUTH_URL}/register`, request)
  return response.data
}

// Login user
export const login = async (request: LoginRequest): Promise<AuthResponse> => {
  const response = await api.post<AuthResponse>(`${AUTH_URL}/login`, request)
  localStorage.setItem('token', response.data.token)
  localStorage.setItem('username', request.username) // store username instead of email
  // Trigger an event for components to react
  window.dispatchEvent(new Event('auth-changed'))
  return response.data
}

// Logout user
export const logout = async (): Promise<void> => {
  localStorage.removeItem('token')
  localStorage.removeItem('username') // clear username
  window.dispatchEvent(new Event('auth-changed'))
}

// Return true if user is authenticated
export const isAuthenticated = (): boolean => {
  return !!localStorage.getItem('token')
}

export const changePassword = async (request: ChangePasswordRequest): Promise<AuthResponse> => {
  const response = await api.post<AuthResponse>(`${AUTH_URL}/change-password`, request)
  return response.data
}
