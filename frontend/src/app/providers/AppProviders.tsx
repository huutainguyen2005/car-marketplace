
import { ClerkProvider, useAuth } from '@clerk/react'
import { QueryClient, QueryClientProvider } from '@tanstack/react-query'
import { useEffect, type ReactNode } from 'react'
import { ClerkEnabledContext } from '@/app/providers/clerk-context'
import { registerAuthTokenGetter } from '@/lib/api-client'

const queryClient = new QueryClient({
  defaultOptions: {
    queries: {
      staleTime: 60_000,
      retry: 1,
      refetchOnWindowFocus: false,
    },
  },
})

function AuthTokenSync() {
  const { getToken, isSignedIn } = useAuth()

  useEffect(() => {
    if (isSignedIn) {
      registerAuthTokenGetter(() => getToken())
    } else {
      registerAuthTokenGetter(null)
    }

    return () => registerAuthTokenGetter(null)
  }, [getToken, isSignedIn])

  return null
}

const clerkPublishableKey = import.meta.env.VITE_CLERK_PUBLISHABLE_KEY as string | undefined

export function AppProviders({ children }: { children: ReactNode }) {
  if (!clerkPublishableKey) {
    return (
      <ClerkEnabledContext.Provider value={false}>
        <QueryClientProvider client={queryClient}>
          {children}
        </QueryClientProvider>
      </ClerkEnabledContext.Provider>
    )
  }

  return (
    <ClerkEnabledContext.Provider value={true}>
      <ClerkProvider
        publishableKey={clerkPublishableKey}
        appearance={{
          options: {
            unsafe_disableDevelopmentModeWarnings: true,
          },
        }}
      >
        <QueryClientProvider client={queryClient}>
          <AuthTokenSync />
          {children}
        </QueryClientProvider>
      </ClerkProvider>
    </ClerkEnabledContext.Provider>
  )
}
