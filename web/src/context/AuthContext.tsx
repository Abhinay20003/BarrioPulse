
import {
    createContext,
    useContext,
    useState,
    type ReactNode,
  } from 'react'

  import {
    setAuthToken,
    clearAuthToken,
  } from '../api/authToken'
  
  import type { Instructor } from '../types/auth'
  
  interface AuthContextType {
    instructor: Instructor | null
    token: string | null
    login: (token: string, instructor: Instructor) => void
    logout: () => void
  }
  
  const AuthContext = createContext<AuthContextType | undefined>(
    undefined
  )
  
  interface AuthProviderProps {
    children: ReactNode
  }
  
  export function AuthProvider({ children }: AuthProviderProps) {
    const [instructor, setInstructor] = useState<Instructor | null>(null)
    const [token, setToken] = useState<string | null>(null)
  
    const login = (newToken: string, newInstructor: Instructor) => {
        setAuthToken(newToken)
      
        setToken(newToken)
        setInstructor(newInstructor)
      }
      
      const logout = () => {
        clearAuthToken()
      
        setToken(null)
        setInstructor(null)
      }
  
    return (
      <AuthContext.Provider
        value={{ instructor, token, login, logout }}
      >
        {children}
      </AuthContext.Provider>
    )
  }
  
  export function useAuth() {
    const context = useContext(AuthContext)
  
    if (!context) {
      throw new Error('useAuth must be used inside AuthProvider')
    }
  
    return context
  }
  