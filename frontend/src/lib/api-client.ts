import axios from 'axios'

type TokenGetter = () => Promise<string | null>

let tokenGetter: TokenGetter | null = null

export function registerAuthTokenGetter(getter: TokenGetter | null) {
  tokenGetter = getter
}

export const apiClient = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api/v1',
  headers: {
    'Content-Type': 'application/json',
  },
})

apiClient.interceptors.request.use(async (config) => {
  if (tokenGetter) {
    const token = await tokenGetter()
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
  }
  return config
})

