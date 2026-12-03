export type UserRole = 'USER' | 'ADMIN'
export type UserStatus = 'ACTIVE' | 'SUSPENDED' | 'DELETED'

export interface UserProfile {
  id: string
  email: string | null
  fullName: string | null
  avatarUrl: string | null
  phone: string | null
  location: string | null
  bio: string | null
  role: UserRole
  status: UserStatus
  createdAt: string
}

export interface UpdateUserProfilePayload {
  fullName?: string
  phone?: string
  location?: string
  bio?: string
  avatarUrl?: string
}

