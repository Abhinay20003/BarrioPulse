
export interface Offering {
    id: string
    instructorId: string
    classType: string
    days: string[]
    timeWindows: string[]
    priceBand: string | null
    language: string | null
    communityArea: string | null
    zip: string | null
    capacity: number | null
    active: boolean
    createdAt: string
    updatedAt: string
  }
  
  export interface OfferingRequest {
    classType: string
    days: string[]
    timeWindows: string[]
    priceBand?: string
    language?: string
    communityArea?: string
    zip?: string
    capacity?: number
  }
  