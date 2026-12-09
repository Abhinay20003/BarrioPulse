
import axiosInstance from './axiosInstance'

import type {
  Instructor,
  LoginRequest,
  LoginResponse,
  RegisterRequest,
} from '../types/auth'

// Register a new instructor
export const registerInstructor = async (
  data: RegisterRequest
): Promise<Instructor> => {
  const response = await axiosInstance.post<Instructor>(
    '/instructors',
    data
  )

  return response.data
}

// Login an existing instructor
export const loginInstructor = async (
  data: LoginRequest
): Promise<LoginResponse> => {
  const response = await axiosInstance.post<LoginResponse>(
    '/instructors/login',
    data
  )

  return response.data
}

// Get the currently authenticated instructor
export const getCurrentInstructor = async (): Promise<Instructor> => {
  const response = await axiosInstance.get<Instructor>(
    '/instructors/me'
  )

  return response.data
}
