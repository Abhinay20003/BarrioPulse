
let authToken: string | null = null

// Save the JWT
export const setAuthToken = (token: string | null): void => {
  authToken = token
}

// Retrieve the JWT
export const getAuthToken = (): string | null => {
  return authToken
}

// Clear the JWT
export const clearAuthToken = (): void => {
  authToken = null
}
