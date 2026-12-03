import { useAuth } from '@clerk/react'
import { Loader2 } from 'lucide-react'
import { Navigate, Outlet, useLocation } from 'react-router-dom'
import { useClerkEnabled } from '@/app/providers/clerk-context'

function ClerkProtectedGuard() {
  const { isLoaded, isSignedIn } = useAuth()
  const location = useLocation()

  if (!isLoaded) {
    return (
      <div className="flex min-h-[50vh] items-center justify-center" role="status" aria-label="Loading authentication">
        <Loader2 className="h-6 w-6 animate-spin text-slate-600" />
        <span className="ml-2 text-sm text-slate-600">Checking session...</span>
      </div>
    )
  }

  if (!isSignedIn) {
    return <Navigate to="/sign-in" state={{ from: location }} replace />
  }

  return <Outlet />
}

export function ProtectedRoute() {
  const clerkEnabled = useClerkEnabled()

  if (!clerkEnabled) {
    return (
      <div className="mx-auto max-w-2xl px-4 py-12">
        <div className="rounded-xl border border-amber-200 bg-amber-50 p-6 text-amber-900">
          <h2 className="text-lg font-semibold">Authentication Not Configured</h2>
          <p className="mt-1 text-sm">
            Set <code className="font-mono">VITE_CLERK_PUBLISHABLE_KEY</code> to access protected routes.
          </p>
        </div>
      </div>
    )
  }

  return <ClerkProtectedGuard />
}

