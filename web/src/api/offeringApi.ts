
import axiosInstance from './axiosInstance'

import type {
  Offering,
  OfferingRequest,
} from '../types/offering'

// Create a new offering
export const createOffering = async (
  data: OfferingRequest
): Promise<Offering> => {
  const response = await axiosInstance.post<Offering>(
    '/offerings',
    data
  )

  return response.data
}

// Get an offering by ID
export const getOfferingById = async (
  id: string
): Promise<Offering> => {
  const response = await axiosInstance.get<Offering>(
    `/offerings/${id}`
  )

  return response.data
}

// Get all offerings belonging to the logged-in instructor
export const getMyOfferings = async (): Promise<Offering[]> => {
  const response = await axiosInstance.get<Offering[]>(
    '/offerings/my'
  )

  return response.data
}

// Get active offerings belonging to the logged-in instructor
export const getMyActiveOfferings = async (): Promise<Offering[]> => {
  const response = await axiosInstance.get<Offering[]>(
    '/offerings/my/active'
  )

  return response.data
}

// Update an existing offering
export const updateOffering = async (
  id: string,
  data: OfferingRequest
): Promise<Offering> => {
  const response = await axiosInstance.put<Offering>(
    `/offerings/${id}`,
    data
  )

  return response.data
}

// Delete an offering
export const deleteOffering = async (
  id: string
): Promise<void> => {
  await axiosInstance.delete(`/offerings/${id}`)
}
