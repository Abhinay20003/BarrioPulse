
export interface Instructor {
    id: string
    email: string
    firstName: string
    lastName: string
    organizationName: string | null
    role: string
    active: boolean
    createdAt: string
  }
  
  export interface RegisterRequest {
    email: string
    password: string
    firstName: string
    lastName: string
    organizationName?: string
  }
  
  export interface LoginRequest {
    email: string
    password: string
  }
  
  export interface LoginResponse {
    token: string
    tokenType: string
    expiresIn: number
    instructor: Instructor
  }
  