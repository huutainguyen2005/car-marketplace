import { apiClient } from '@/lib/api-client'
import type { ApiResponse } from '@/types/api'
import type { UpdateUserProfilePayload, UserProfile } from '@/types/user'

export const userService = {
  async getMyProfile(): Promise<UserProfile> {
    const response = await apiClient.get<ApiResponse<UserProfile>>('/users/me')
    return response.data.data
  },

  async updateMyProfile(payload: UpdateUserProfilePayload): Promise<UserProfile> {
    const response = await apiClient.put<ApiResponse<UserProfile>>('/users/me', payload)
    return response.data.data
  },
}

